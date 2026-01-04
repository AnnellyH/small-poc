pipeline {
    agent any

    tools {
        maven 'Maven-3.9.9'
        jdk 'JDK-17'
    }

    environment {
        BROWSERSTACK_USERNAME = credentials('browserstack-username')
        BROWSERSTACK_ACCESS_KEY = credentials('browserstack-access-key')
    }

    parameters {
        choice(
            name: 'TEST_SUITE',
            choices: ['testng-all.xml', 'testng-ios.xml', 'testng-android.xml', 'testng-api.xml'],
            description: 'Select test suite to run'
        )
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Run Tests') {
            steps {
                script {
                    try {
                        sh """
                            mvn test \
                            -Dsurefire.suiteXmlFiles=src/test/resources/testng-suites/${params.TEST_SUITE} \
                            -DBROWSERSTACK_USERNAME=${BROWSERSTACK_USERNAME} \
                            -DBROWSERSTACK_ACCESS_KEY=${BROWSERSTACK_ACCESS_KEY}
                        """
                    } catch (Exception e) {
                        currentBuild.result = 'UNSTABLE'
                        echo "Tests failed, but continuing to generate report"
                    }
                }
            }
        }

        stage('Generate Allure Report') {
            steps {
                script {
                    allure([
                        includeProperties: false,
                        jdk: '',
                        properties: [],
                        reportBuildPolicy: 'ALWAYS',
                        results: [[path: 'target/allure-results']]
                    ])
                }
            }
        }

        stage('Publish Results') {
            steps {
                publishHTML([
                    allowMissing: false,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'target/allure-report',
                    reportFiles: 'index.html',
                    reportName: 'Allure Report',
                    reportTitles: 'Mobile Automation Test Report'
                ])
            }
        }
    }

    post {
        always {
            echo 'Pipeline execution completed'
            cleanWs()
        }
        success {
            echo 'All tests passed successfully!'
        }
        failure {
            echo 'Pipeline failed!'
        }
        unstable {
            echo 'Some tests failed, please check Allure report for more details'
        }
    }
}
