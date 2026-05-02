pipeline {
    agent any

    environment {
        IMAGE_NAME = "aero-weather-app"
    }

    stages {
        stage('Secret Validation') {
            steps {
                script {
                    if (!env.OPENWEATHER_KEY || !env.CHECKWX_KEY) {
                        error("Missing required API keys: OPENWEATHER_KEY and/or CHECKWX_KEY")
                    }
                }
            }
        }
        
        stage('Unit Test') {
            steps {
                sh 'mvn clean test'
            }
        }
        
        stage('Docker Build') {
            steps {
                sh "docker build -t ${IMAGE_NAME} ."
            }
        }
        
        stage('Local Deploy') {
            steps {
                sh 'docker rm -f weather-app || true'
                sh "docker run -d --name weather-app -p 8080:8080 -e OPENWEATHER_KEY=${OPENWEATHER_KEY} -e CHECKWX_KEY=${CHECKWX_KEY} ${IMAGE_NAME}"
            }
        }
    }
}
