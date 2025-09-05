def call(Map config=[:]) {
    echo "Deploying to Kubernetes"
    echo "Namespace: ${config.namespace}"
    echo "Image: ${config.image}"
    echo "Port: ${config.port}"
    return [label: config.label]
}