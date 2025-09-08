#!/usr/bin/env groovy
import mx.com.xoco.nuniez.lentiummmx.util.yml.MyYaml

/**
 * A helper function to define a Kubernetes pod template.
 *
 * @param config A map containing the pod template configuration.
 *               - name: The name of the pod template.
 *               - localYaml: The YAML definition for the pod template.
 * @return A map representing the Kubernetes pod template configuration for the pipeline agent.
 */
def call(Map config) {
    // return [label: config.name, yaml: config.localYaml]
    String name = config.get('name', 'base')
    String cloud = config.get('cloud', 'pplus-tools')
    String localYaml = config.get('localYaml', '')
    Boolean showRawYaml = config.get('showRawYaml', true)
    Boolean debug = config.get('debug', false)
    String activeDeadlineSeconds = config.get('activeDeadlineSeconds', '1800')
    String idleMinutes = config.get('idleMinutes', '15')

    def ret = [:]
    def templates = []
    if (localYaml) {
        templates.add(localYaml)
    }
    def myyaml = new MyYaml()
    def final_template = myyaml.merge(templates)

    if (debug) {
        println templates.dump()
        ret['podRetention'] = onFailure()
        ret['activeDeadlineSeconds'] = activeDeadlineSeconds
        ret['idleMinutes'] = idleMinutes
    }

    ret['label'] = name
    ret['cloud'] = cloud
    ret['yaml'] = final_template
    ret['showRawYaml'] = showRawYaml
    return ret
}