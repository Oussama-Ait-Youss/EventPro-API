
pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
    }

    triggers {
        githubPush()
    }

    stages {

        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Environment Verification') {
            steps {
                sh 'chmod +x mvnw'
                sh 'java -version'
                sh './mvnw -version'
            }
        }

        stage('3. Build, Tests & JaCoCo') {
            steps {
                sh './mvnw clean verify'
            }
        }

        stage('4. SonarQube Static Analysis') {
            steps {
                withSonarQubeEnv('SonarQube-Server') {
                    sh '''
                        ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar
                    '''
                }
            }
        }

        stage('5. Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('6. Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true

            archiveArtifacts artifacts: 'target/site/jacoco/**/*',
                             allowEmptyArchive: true
        }

        success {
            echo 'EventPro pipeline completed successfully!'
        }

        failure {
            echo 'EventPro pipeline failed. Check the console output.'
        }
    }
}

// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
// hadaaaaaaaaaaaaaaaaaaaaaaaaaaaa test akldsfjsdalfjalksdjf
