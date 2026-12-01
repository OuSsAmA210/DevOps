pipeline {
    agent any

    tools {
        maven 'Maven'   // nom configuré dans Jenkins (Global Tool Configuration)
        jdk 'JDK17'     // idem, à adapter
    }

    environment {
        REGISTRY      = 'docker.io'              // ou localhost:5000
        REGISTRY_USER = 'oussama123444'
        IMAGE_LOCAL   = 'backend-app:latest'
        IMAGE_REMOTE  = "${REGISTRY}/${REGISTRY_USER}/backend-app:latest"
        NETWORK       = 'app-net'
        DB_NAME       = 'springdb'
        DB_ROOT_PWD   = 'root'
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
                    sh 'mvn clean package -DskipTests'                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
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
            steps {
                withCredentials([usernamePassword(
                        credentialsId: 'registry-credentials',
                        usernameVariable: 'REG_USER',
                        passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker push ${IMAGE_REMOTE}
                        docker logout ${REGISTRY}
                    '''
                }
            }
        }

        stage('Déploiement MySQL') {
            steps {
                sh '''
                    docker network inspect ${NETWORK} >/dev/null 2>&1 || docker network create ${NETWORK}

                    if [ -z "$(docker ps -q -f name=^mysql$)" ]; then
                        docker rm -f mysql || true
                        docker run -d --name mysql \
                            --network ${NETWORK} \
                            -e MYSQL_ROOT_PASSWORD=${DB_ROOT_PWD} \
                            -e MYSQL_DATABASE=${DB_NAME} \
                            -p 3306:3306 \
                            mysql:8.0
                    fi
                '''
                // Laisser à MySQL le temps de démarrer
                sh 'sleep 30'
            }
        }

        stage('Déploiement backend-app') {
            steps {
                withCredentials([usernamePassword(
                        credentialsId: 'registry-credentials',
                        usernameVariable: 'REG_USER',
                        passwordVariable: 'REG_PASS')]) {
                    sh '''
                        # 1. Arrêter et supprimer l'ancien conteneur
                        docker stop backend-app || true
                        docker rm backend-app || true

                        # 2. Récupérer l'image publiée
                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker pull ${IMAGE_REMOTE}
                        docker logout ${REGISTRY}

                        # 3. Lancer le nouveau conteneur
                        docker run -d --name backend-app \
                            --network ${NETWORK} \
                            -p 8081:8080 \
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
                    echo "===== logs backend-app ====="
                    docker logs backend-app
                '''
            }
        }
    }

    post {
        success { echo 'Pipeline CD terminé avec succès.' }
        failure { echo 'Échec du pipeline.' }
    }
}