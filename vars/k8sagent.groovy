/**
 * A helper function to define a Kubernetes pod template.
 *
 * @param config A map containing the pod template configuration.
 *               - name: The name of the pod template.
 *               - localYaml: The YAML definition for the pod template.
 * @return A map representing the Kubernetes pod template configuration for the pipeline agent.
 */
def call(Map config) {
    return [label: config.name, yaml: config.localYaml]
}