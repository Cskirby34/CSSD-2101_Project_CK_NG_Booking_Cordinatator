# CSSD-2102_Project
Requirements
JDK 21 or newer (the project is compiled with release 21; we ran it on JDK 27) . IntelliJ is currently using JDK 27.
Maven, installed with IntelliJ or installed on its own.
Git to clone the project.
No other setup is required . 
1. To get the code
git clone https://github.com/Cskirby34/CSSD-2101_Project_CK_NG_Booking_Cordinatator.git
cd CSSD-2101_Project_CK_NG_Booking_Cordinatator/studyroombooking
The pom.xml is in the studyroombooking folder. Run all Maven commands from there.
2. IntelliJ IDEA File > Open, select the studyroombooking folder 

Wait for the Maven import to finish. If the Maven panel looks empty, click the reload icon (circular arrows).
Build: go to Build > Rebuild Project.
Run the program: click clean then click test 



3. Expected results
mvn clean test should finish with BUILD SUCCESS and a line saying Tests run: Tests run: 76, Failures: 0, Errors: 0, Skipped: 0
The tests are in src/test/java/com/studyroom/booking/:
RoomTest
TimeSlotTest
AvailabilityServiceTest
EligibilityPolicyTest
BookingServiceTest
BookingIntegrationTest, which includes a 10-thread concurrency test
4. Troubleshooting
'mvn' is not recognized: use IntelliJ , or install Maven and use power shell
invalid target release, or release version not supported: your JDK doesn't match the version in pom.xml. In IntelliJ, go to File > Project Structure > Project and set the SDK to match.
Tests pass in IntelliJ but you want to double-check in case : run mvn clean test, which rebuilds from scratch.

5. Project layout
studyroombooking/
  pom.xml
  src/main/java/com/studyroom/booking/
    model/        Room, Booker, Booking, TimeSlot, RoomFeatures, BookingStatus
    policy/       EligibilityPolicy, EligibilityResult, ActiveBookingLimitPolicy
    repository/   BookingRepository, InMemoryBookingRepository
    service/      AvailabilityService, BookingService
    exception/    BookingConflictException, ValidationException
    Main.java
  src/test/java/com/studyroom/booking/   (the test classes listed above)


