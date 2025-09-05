import groovy.transform.Field

@Field final String GITHUB_API_BASE = "https://api.github.com/repos/"

/**
 * Submits a job file to a GitHub repository. It will create a new file or update an existing one.
 *
 * @param repo The full URL of the GitHub repository (e.g., "https://github.com/owner/repo").
 * @param branch The target branch.
 * @param path The full path to the file within the repository.
 * @param content The content of the file to be written.
 * @param token The GitHub personal access token for authentication.
 */
def call(String repo, String branch, String path, String content, String token) {
    def repoApiUrl = repo.replace('github.com/', 'api.github.com/repos/')
    def fileApiUrl = "${repoApiUrl}/contents/${path}"

    // Base64 encode the content
    def encodedContent = content.bytes.encodeBase64().toString()

    // Check if the file already exists to get its SHA
    def getResponse = sh(
        returnStdout: true,
        script: """
            curl -s -o /dev/stderr -w "%{http_code}" \\
                 -H "Accept: application/vnd.github+json" \\
                 -H "Authorization: token ${token}" \\
                 '${fileApiUrl}?ref=${branch}'
        """
    ).trim()

    def sha = null
    if (getResponse == "200") {
        // File exists, need SHA to update. We need to re-run curl to get the body.
        def fileMeta = sh(returnStdout: true, script: "curl -s -H \"Accept: application/vnd.github+json\" -H \"Authorization: token ${token}\" '${fileApiUrl}?ref=${branch}'")
        def fileJson = readJSON(text: fileMeta)
        sha = fileJson.sha
    }

    // Prepare payload for GitHub API
    def payload = [
        message: "Jenkins: Upserting Locust job ${path}",
        committer: [
            name: 'ParamountPlus Jenkins [bot]',
            email: '83432198+paramountplus-jenkins[bot]@users.noreply.github.com'
        ],
        branch: branch,
        content: encodedContent
    ]

    if (sha) {
        payload.sha = sha
    }

    def payloadJson = writeJSON(returnText: true, json: payload)

    // Create or update the file
    sh "curl -sX PUT -H 'Accept: application/vnd.github+json' -H 'Authorization: token ${token}' '${fileApiUrl}' -d '${payloadJson}'"
}