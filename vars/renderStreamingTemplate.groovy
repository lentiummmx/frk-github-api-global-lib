// import groovy.text.StreamingTemplateEngine

def call(input, variables) {
  def engine = new groovy.text.StreamingTemplateEngine()
  return engine.createTemplate(input).make(variables).toString()
}