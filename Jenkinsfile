pipeline {
    agent any

    parameters {
        booleanParam(name: 'DEPLOY_TO_AWS', defaultValue: false,
                description: 'Run stages 9-12 (AWS credentials, Terraform, kubeconfig, EKS deploy). May create billable AWS resources.')
        string(name: 'AWS_REGION', defaultValue: 'us-east-1', description: 'AWS region')
        string(name: 'CLUSTER_NAME', defaultValue: 'foyer-eks', description: 'EKS cluster name')
    }

    environment {
        JAVA_HOME       = '/opt/java17'
        PATH            = "/opt/java17/bin:${env.PATH}"
        NEXUS_URL       = 'http://172.17.0.1:8081'
        SONAR_URL       = 'http://172.17.0.1:9000'
        TEST_DB_URL     = 'jdbc:mysql://172.17.0.1:3307/tpFoyer17_test?createDatabaseIfNotExist=true&useUnicode=true&serverTimezone=UTC'
        IMAGE_NAME      = 'seifbchini/tpfoyer'
        RELEASE_VERSION = "1.0.${env.BUILD_NUMBER}"
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('CHECKOUT GIT') {
            steps {
                checkout scm
                sh 'git log -1 --pretty=format:"%h | %an | %s"'
            }
        }

        stage('MVN CLEAN') {
            steps {
                sh 'mvn -B clean'
            }
        }

        stage('ARTIFACT CONSTRUCTION') {
            steps {
                sh 'mvn -B package -DskipTests'
            }
        }

        stage('UNIT TESTS') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('MVN SONARQUBE') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    sh '''
                        mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                            -Dsonar.projectKey=tpfoyer17 \
                            -Dsonar.projectName=tpFoyer-17 \
                            -Dsonar.host.url="$SONAR_URL" \
                            -Dsonar.token="$SONAR_TOKEN"
                    '''
                }
            }
        }

        stage('PUBLISH TO NEXUS') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nexus-creds',
                        usernameVariable: 'NEXUS_USER', passwordVariable: 'NEXUS_PASS')]) {
                    sh '''
                        echo "== SNAPSHOT =="
                        mvn -B -s ci/maven-settings.xml deploy -DskipTests -Dnexus.url="$NEXUS_URL"

                        echo "== RELEASE $RELEASE_VERSION =="
                        cp pom.xml pom.xml.orig
                        mvn -B versions:set -DnewVersion="$RELEASE_VERSION" -DgenerateBackupPoms=false -q
                        mvn -B -s ci/maven-settings.xml deploy -DskipTests -Dnexus.url="$NEXUS_URL"
                        cp pom.xml.orig pom.xml && rm pom.xml.orig
                    '''
                }
            }
        }

        stage('BUILDING OUR IMAGE') {
            steps {
                sh '''
                    docker build \
                        --build-arg JAR_FILE="target/tpFoyer-17-${RELEASE_VERSION}.jar" \
                        -t "$IMAGE_NAME:$RELEASE_VERSION" -t "$IMAGE_NAME:latest" .
                    docker images "$IMAGE_NAME"
                '''
            }
        }

        stage('DEPLOY OUR IMAGE') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                        usernameVariable: 'DH_USER', passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push "$IMAGE_NAME:$RELEASE_VERSION"
                        docker push "$IMAGE_NAME:latest"
                        docker logout
                    '''
                }
            }
        }

        stage('Test AWS Credentials') {
            when { expression { params.DEPLOY_TO_AWS } }
            steps {
                script {
                    withAws {
                        sh 'aws sts get-caller-identity'
                    }
                }
            }
        }

        stage('SETUP TERRAFORM') {
            when { expression { params.DEPLOY_TO_AWS } }
            steps {
                script {
                    withAws {
                        dir('terraform') {
                            sh '''
                                terraform init -input=false
                                terraform validate
                                terraform plan -input=false -out=tfplan
                            '''
                        }
                    }
                    input message: 'Review the Terraform plan above. Apply it? This creates billable AWS resources (EKS).',
                          ok: 'Apply'
                    withAws {
                        dir('terraform') {
                            sh 'terraform apply -input=false tfplan'
                        }
                    }
                }
            }
        }

        stage('UPDATE KUBECONFIG') {
            when { expression { params.DEPLOY_TO_AWS } }
            steps {
                script {
                    withAws {
                        sh 'aws eks update-kubeconfig --name "$CLUSTER_NAME" --region "$AWS_REGION"'
                        sh 'kubectl get nodes'
                    }
                }
            }
        }

        stage('DEPLOY TO AWS KUBERNETES') {
            when { expression { params.DEPLOY_TO_AWS } }
            steps {
                script {
                    withAws {
                        sh '''
                            # DB secret is generated once in the cluster: it is never stored in Git or Jenkins
                            kubectl get secret foyer-db >/dev/null 2>&1 || kubectl create secret generic foyer-db \
                                --from-literal=mysql-root-password="$(head -c 16 /dev/urandom | od -An -tx1 | tr -d ' \n')" \
                                --from-literal=mysql-password="$(head -c 16 /dev/urandom | od -An -tx1 | tr -d ' \n')"
                            kubectl apply -f k8s/
                            kubectl set image deployment/foyer-app foyer-app="$IMAGE_NAME:$RELEASE_VERSION"
                            kubectl rollout status deployment/foyer-mysql --timeout=300s
                            kubectl rollout status deployment/foyer-app --timeout=420s
                            kubectl get pods,svc -o wide
                        '''
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/*.jar', allowEmptyArchive: true, fingerprint: true
        }
        success {
            script { notifyByEmail('SUCCESS') }
        }
        failure {
            script { notifyByEmail('FAILURE') }
        }
    }
}

def withAws(Closure body) {
    withCredentials([
            string(credentialsId: 'aws-access-key-id', variable: 'AWS_ACCESS_KEY_ID'),
            string(credentialsId: 'aws-secret-access-key', variable: 'AWS_SECRET_ACCESS_KEY'),
            string(credentialsId: 'aws-session-token', variable: 'AWS_SESSION_TOKEN')]) {
        withEnv(["AWS_REGION=${params.AWS_REGION}", "AWS_DEFAULT_REGION=${params.AWS_REGION}",
                 "CLUSTER_NAME=${params.CLUSTER_NAME}"]) {
            body()
        }
    }
}

def notifyByEmail(String status) {
    try {
        emailext(
                to: 'seifbchini7@gmail.com',
                subject: "[Jenkins] ${status}: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                body: "Build ${env.JOB_NAME} #${env.BUILD_NUMBER} finished with status ${status}.\n${env.BUILD_URL}")
    } catch (Exception e) {
        echo "Email notification not sent: ${e.message}"
    }
}
