# kotlin_project

Group 12
Renat Shevchuk
Viktoriia Nimchenko

#run project
kotlinc src/main/kotlin/domain/*.kt src/main/kotlin/Main.kt -include-runtime -d app.jar
kotlinc $(find src/main/kotlin -name "*.kt") -include-runtime -d app.jar
java -jar app.jar

./gradlew run

for check compile
./gradlew compileKotlin

for rescueCase view

## field in form/class attr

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

## column names for facilities

facilitiesTable - table name
facIdColumn - id
nameColumn - name
locationColumn -location
capacityColumn - capacity
statusColumn - status

## form field names

facIdField - ID
facNameField - name
locationComboBox - location
capacitySpinner - capacity
typeComboBox - type
availabilitiesComboBox - availability

### check box grid

facSpeciesGrid - grid name
foxChackBox - fox
hedgehogCheckBox - hedgehog
rabbitCheckBox - rabbit
squirrelCheckBox - squirrel
owlCheckBox - owl
deerCheckBox - deer
badgerCheckBox - badger

## checkbox grid for facility feature

featureGrid - grid name Facility Available
treatmentCheckBox - medical treatment
temperatureCheckBox - Temperature Control
quarantineCheckBox - Quarantine
outdoorCheckBox - Outdoor Access
flightCheckBox - Flight Space
heatingCheckBox - Heating
waterCheckBox - Water Access
surgeryCheckBox - Surgery
rehabilitCheckBox - Rehabilitation

## column names for equipment

equipmentTable - table name
eqIdColumn - ID
typeColumn - type
locationColumn - location
quantityColumn - quantity
availabilityColumn - availability

## field names for grid equipment

eqIdField - ID
typeComboBox - type
locationComboBox - location
quantitySpinner - quantity
availabilitiesComboBox

## table for staff

staffTable - staff table name
staffIdColumn - ID
nameColumn - name
roleColumn - role
qualificationsColumn - qualifications
availabilityColumn - availability

## field for staff

staffIdField - ID
nameField - name
roleComboBox - role
availabilityComboBox - availability

### skills grid checkboxes

skillsGrid - grid name
handlingCheckBox - Wildlife Handling
veterinaryCheckBox - Veterinary Medicine
feedingCheckBox - Animal Feeding
transportCheckBox - Transport
maintCheckBox - Enclosure Maintenance
aidCheckBox - First Aid
rehabilitatioCheckBox - Rehabilitation

#### Skils

Wildlife Handling - working with wild amimals -
Veterinary Medicine - medicine
Animal Feeding - feeding
Transport - transportation
Enclosure Maintenance
First Aid - aid
Rehabilitation

## Animals View

## table

animalsCareTable - table name

animalIdColumn - ID
rescueIdColumn - Rescue Case
speciesColumn - species
statusColumn - status
facilityColumn - Facility Type

## main grid

animalIdField - id
caseCombobox - resque case
speciesComboBox - species
sexComboBox - sex
conditionComboBox - condition
requirementsGrid - Care requirements
rehCaseTextArea - Rehabilitation Case
staffSkillsGrid - staff skills
equipmentGrid - Equipment
featureGrid - Facilities Feature
typeComboBox - Facility Type
statusComboBox - Rehabilitation Status
assignedFacComboBox - Assigned Facility

### Equipment Type

TRANSPORT - Transport Cage
INCUBATOR -Incubator
PROTECTIVE - Protective Equipment
EXAMINATION - Examination Kit
AID - First Aid Kit
HEATING - Heating Pad
SURGICAL - Surgical Kit
FEEDING - Feeding Equipment
SCALE - Weighing Scale

## Ideas for optimization

Viktoriia:
Task (b)

- Add confirmation to edit button
- Add search field
