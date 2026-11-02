# kotlin_project

kotlinc src/main/kotlin/domain/*.kt src/main/kotlin/Main.kt -include-runtime -d app.jar
kotlinc $(find src/main/kotlin -name "*.kt") -include-runtime -d app.jar
java -jar app.jar


./gradlew run

for check compile
./gradlew compileKotlin

for rescueCase view

field in form/class attr
caseIdField.text = formatCaseReference(rescueCase.caseId)
        rescueDatePicker.value = rescueCase.reportedDate
        locationField.text = rescueCase.location
        speciesComboBox.value = rescueCase.reportedSpecies
        animalCountSpinner.valueFactory.value = rescueCase.animalCount
        statusComboBox.value = rescueCase.status
        reportedConditionArea.text = rescueCase.reportedCondition
        assessmentArea.text = rescueCase.initialAssessment
        requiredCareComboBox.value = rescueCase.requiredCare
        notesArea.text = rescueCase.description