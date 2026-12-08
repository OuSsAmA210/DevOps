pipeline {
    agent any

    tools {
        maven 'Maven'
        jdk 'JDK17'
    }

    environment {
        REGISTRY = 'docker.io'
        REGISTRY_USER = 'oussama123444'

        IMAGE_LOCAL = 'backend-app:latest'
        IMAGE_REMOTE = "${REGISTRY}/${REGISTRY_USER}/backend-app:latest"

        NETWORK = 'app-net'
        DB_NAME = 'springdb'
        DB_ROOT_PWD = 'root'
    }

    stages {

        stage('Checkout Git') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }

            post {
                always {
                    junit allowEmptyResults: true,
                            testResults: 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh '''
                mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                -Dsonar.projectKey=DevOps \
                -Dsonar.projectName=DevOps \
                -DskipTests
                '''
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {

                    sh "docker build -t ${IMAGE_LOCAL} ."

                    sh "docker tag ${IMAGE_LOCAL} ${IMAGE_REMOTE}"
                }
            }
        }

        stage('Docker Push') {
            when {
                expression { false }
            }
            steps {
                withCredentials([
                        usernamePassword(
                                credentialsId: 'registry-credentials',
                                usernameVariable: 'REG_USER',
                                passwordVariable: 'REG_PASS'
                        )
                ]) {

                    sh '''
                    echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin

                    docker push ${IMAGE_REMOTE}

                    docker logout ${REGISTRY}
                    '''
                }
            }
        }
        stage('Docker Compose Deploy - Atelier 5') {
            steps {
                sh '''
            docker compose version
            docker compose -p devops-appgestiondesprojets up -d --no-build        '''
            }
        }

        stage('Déploiement MySQL') {
            when {
                expression { false }
            }
            steps {

                sh '''
                docker network inspect ${NETWORK} >/dev/null 2>&1 || docker network create ${NETWORK}

                docker rm -f mysql || true

                docker run -d \
                --name mysql \
                --network ${NETWORK} \
                -e MYSQL_ROOT_PASSWORD=${DB_ROOT_PWD} \
                -e MYSQL_DATABASE=${DB_NAME} \
                -p 3306:3306 \
                mysql:8.0
                '''

                sh 'sleep 30'
            }
        }

        stage('Déploiement backend-app') {
            when {
                expression { false }
            }
            steps {

                withCredentials([
                        usernamePassword(
                                credentialsId: 'registry-credentials',
                                usernameVariable: 'REG_USER',
                                passwordVariable: 'REG_PASS'
                        )
                ]) {

                    sh '''
                    docker stop backend-app || true
                    docker rm backend-app || true

                    echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin

                    docker pull ${IMAGE_REMOTE}

                    docker logout ${REGISTRY}

                    docker run -d \
                    --name backend-app \
                    --network ${NETWORK} \
                    -p 8081:8089 \
                    -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/${DB_NAME}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
                    -e SPRING_DATASOURCE_USERNAME=root \
                    -e SPRING_DATASOURCE_PASSWORD=${DB_ROOT_PWD} \
                    ${IMAGE_REMOTE}
                    '''
                }
            }
        }

        stage('Vérification') {
            steps {
                sh '''
        sleep 20

        echo "===== docker ps ====="
        docker ps

        echo "===== logs backend-atelier5 ====="
        docker logs backend-atelier5

        echo "===== Test endpoint ====="
        curl -f http://host.docker.internal:8082/entreprise/all
        '''
            }
        }

    }

    post {

        success {
            echo 'Pipeline CD + SonarQube terminé avec succès.'
        }

        failure {
            echo 'Échec du pipeline.'
        }
    }
}