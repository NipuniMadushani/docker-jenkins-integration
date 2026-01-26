pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    environment {
        APP_NAME = "email-service"
        DOCKER_IMAGE = "nipuni1994/email-filter-jenkins-docker-aws"
    }

    stages {
        stage('Checkout Code') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/NipuniMadushani/docker-jenkins-integration.git'
            }
        }

        stage('Build with Maven') {
            steps {
                bat 'mvn clean package -DskipTests'
            }
        }

/*         stage('Docker Login') {
            steps {
                withCredentials([string(credentialsId: 'dockerhub-creds', variable: 'DOCKER_TOKEN')]) {
                    bat 'echo %DOCKER_TOKEN% | docker login -u nipuni1994 --password-stdin'
                }
            }
        } */

        stage('Docker Build') {
            steps {
                bat 'docker build -t %DOCKER_IMAGE%:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                bat 'docker push %DOCKER_IMAGE%:latest'
            }
        }

        stage('Docker Run') {
            steps {
                bat '''
                docker stop %APP_NAME% || echo "Container not running"
                docker rm %APP_NAME% || echo "Container not found"
                docker run -d --name %APP_NAME% -p 8096:8096 %DOCKER_IMAGE%:latest
                '''
            }
        }
    }
}
