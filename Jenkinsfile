pipeline {
    agent any

    parameters {
        booleanParam(name: 'DEPLOY_PROD', defaultValue: false, description: 'Deploy production sau khi staging thành công')
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        IMAGE = "sample-app:${env.BUILD_NUMBER}"
    }

    triggers {
        githubPush()
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B -DskipTests clean package'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    recordCoverage(tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']])
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build --build-arg APP_VERSION=$BUILD_NUMBER -t $IMAGE .'
            }
        }
        stage('Deploy Staging') {
            when {
                anyOf {
                    branch 'main'                            // job Multibranch
                    expression { env.BRANCH_NAME == null }   // job Pipeline thường
                }
            }
            steps {
                sh '''
                    docker rm -f sample-app-staging || true
                    docker run -d --name sample-app-staging -p 127.0.0.1:8081:8080 $IMAGE
                '''
            }
        }
        stage('Smoke Test') {
            when {
                anyOf {
                    branch 'main'                            // job Multibranch
                    expression { env.BRANCH_NAME == null }   // job Pipeline thường
                }
            }
            steps {
                retry(5) {
                    sleep 2
                    sh 'docker exec sample-app-staging bash -c "exec 3<>/dev/tcp/localhost/8080"'
                }
            }
        }
        stage('Approve') {
            when {
                beforeInput true
                branch 'main'
                expression { params.DEPLOY_PROD }
            }
            input {
                message 'Deploy lên production?'
                ok 'Deploy'
            }
            steps {
                echo 'Đã được duyệt'
            }
        }
        stage('Deploy Production') {
            when {
                branch 'main'
                expression { params.DEPLOY_PROD }
            }
            steps {
                sh '''
                    docker rm -f sample-app-prod || true
                    docker run -d --name sample-app-prod -p 127.0.0.1:8082:8080 $IMAGE
                '''
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'target/sample-app.jar', fingerprint: true
        }
        failure {
            echo 'Pipeline thất bại: xem log của stage màu đỏ.'
        }
    }
}
