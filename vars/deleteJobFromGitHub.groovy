import groovy.transform.Field

@Field final String GITHUB_API_BASE = "https://api.github.com/repos/"

/**
 * Deletes a job file from a GitHub repository.
 *
 * @param repo The full URL of the GitHub repository (e.g., "https://github.com/owner/repo").
 * @param branch The target branch.
 * @param path The full path to the file within the repository to be deleted.
 * @param token The GitHub personal access token for authentication.
 */
def call(String repo, String branch, String path, String token) {
    def repoApiUrl = repo.replace('github.com/', 'api.github.com/repos/')
    def fileApiUrl = "${repoApiUrl}/contents/${path}"

    // First, get the SHA of the file to be deleted.
    def getResponse = sh(
        returnStdout: true,
        script: """
            curl -s -o /dev/stderr -w "%{http_code}" \\
                 -H "Accept: application/vnd.github+json" \\
                 -H "Authorization: token ${token}" \\
                 '${fileApiUrl}?ref=${branch}'
        """
    ).trim()

    if (getResponse != "200") {
        echo "File not found or error getting file, skipping deletion. Status: ${getResponse}"
        return // Exit gracefully if the file doesn't exist
    }

    def fileMeta = sh(returnStdout: true, script: "curl -s -H \"Accept: application/vnd.github+json\" -H \"Authorization: token ${token}\" '${fileApiUrl}?ref=${branch}'")
    def fileJson = readJSON(text: fileMeta)
    def sha = fileJson.sha

    // Prepare payload for deletion
    def payload = [
        message: "Jenkins: Deleting Locust job ${path}",
        committer: [ name: 'ParamountPlus Jenkins [bot]', email: '83432198+paramountplus-jenkins[bot]@users.noreply.github.com' ],
        branch: branch,
        sha: sha
    ]
    def payloadJson = writeJSON(returnText: true, json: payload)

    // Delete the file
    sh "curl -sX DELETE -H 'Accept: application/vnd.github+json' -H 'Authorization: token ${token}' '${fileApiUrl}' -d '${payloadJson}'"
}