variable "aws_region" {
  description = "AWS region (Learner Lab: us-east-1)"
  type        = string
  default     = "us-east-1"
}

variable "cluster_name" {
  description = "EKS cluster name"
  type        = string
  default     = "foyer-eks"
}

variable "kubernetes_version" {
  description = "EKS Kubernetes version (must be in standard support)"
  type        = string
  default     = "1.36"
}

variable "lab_role_name" {
  description = "Existing IAM role used for the cluster and the nodes (Learner Lab cannot create roles)"
  type        = string
  default     = "LabRole"
}

variable "availability_zones" {
  description = "AZs of the default VPC whose subnets are used (us-east-1e is skipped: EKS does not support it)"
  type        = list(string)
  default     = ["us-east-1a", "us-east-1b", "us-east-1c"]
}

variable "node_instance_type" {
  description = "Worker node instance type"
  type        = string
  default     = "t3.medium"
}

variable "node_desired_size" {
  type    = number
  default = 2
}

variable "node_min_size" {
  type    = number
  default = 1
}

variable "node_max_size" {
  type    = number
  default = 3
}
