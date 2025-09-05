def call(Map config=[:]) {
    echo "Sending slack message to ${config.channel}"
    echo "Message: ${config.message}"
    echo "With color: ${config.color}"
}