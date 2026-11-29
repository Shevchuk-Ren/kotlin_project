package matching

object ResourceMatcher {
    def availableResources(
        resources: List[String]
    ): List[String] = 
    resources.filter(_.nonEmpty)
}