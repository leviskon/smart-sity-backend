node('master') {
    try {
        stage('Checkout') {
            checkout scm
        }
        stage ('Build') {
            sh 'chmod +x gradlew'
   	        sh './gradlew :quote_storage:build'
        }
        stage ('Deploy to Kube') {
        }
    } catch (Exception e) {
        currentBuild.result = "FAILURE"
        println "FAILURE $e"
        commonNotifyAboutBuildStatus(status: currentBuild.result, exception: e)
        throw e
    } finally {
        println("finally action")
    }
}