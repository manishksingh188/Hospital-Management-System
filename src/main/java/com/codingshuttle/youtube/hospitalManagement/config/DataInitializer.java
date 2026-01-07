package com.codingshuttle.youtube.hospitalManagement.config;

import com.codingshuttle.youtube.hospitalManagement.entity.*;
import com.codingshuttle.youtube.hospitalManagement.entity.type.AuthProviderType;
import com.codingshuttle.youtube.hospitalManagement.entity.type.BloodGroupType;
import com.codingshuttle.youtube.hospitalManagement.entity.type.RoleType;
import com.codingshuttle.youtube.hospitalManagement.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (doctorRepository.count() > 0) {
            log.info("Database already contains data. Skipping data initialization.");
            return;
        }

        log.info("Initializing database with dummy data...");

        // Create 10 Doctors with Users
        List<DoctorData> doctorsData = List.of(
            new DoctorData("Dr. Rajesh Kumar", "rajesh.kumar@hospital.com", "Cardiology", "cardio123"),
            new DoctorData("Dr. Priya Sharma", "priya.sharma@hospital.com", "Dermatology", "derma123"),
            new DoctorData("Dr. Amit Patel", "amit.patel@hospital.com", "Orthopedics", "ortho123"),
            new DoctorData("Dr. Sneha Reddy", "sneha.reddy@hospital.com", "Pediatrics", "ped123"),
            new DoctorData("Dr. Vikram Singh", "vikram.singh@hospital.com", "Neurology", "neuro123"),
            new DoctorData("Dr. Anjali Mehta", "anjali.mehta@hospital.com", "Oncology", "onco123"),
            new DoctorData("Dr. Ravi Verma", "ravi.verma@hospital.com", "Psychiatry", "psych123"),
            new DoctorData("Dr. Kavita Nair", "kavita.nair@hospital.com", "Gynecology", "gyno123"),
            new DoctorData("Dr. Manoj Iyer", "manoj.iyer@hospital.com", "General Surgery", "surg123"),
            new DoctorData("Dr. Sunita Kapoor", "sunita.kapoor@hospital.com", "ENT", "ent123")
        );

        List<Doctor> doctors = doctorsData.stream().map(doctorData -> {
            User user = User.builder()
                    .username(doctorData.email)
                    .password(passwordEncoder.encode(doctorData.password))
                    .providerType(AuthProviderType.EMAIL)
                    .roles(Set.of(RoleType.DOCTOR))
                    .build();
            user = userRepository.save(user);

            Doctor doctor = Doctor.builder()
                    .name(doctorData.name)
                    .email(doctorData.email)
                    .specialization(doctorData.specialization)
                    .user(user)
                    .build();
            return doctorRepository.save(doctor);
        }).toList();

        log.info("Created {} doctors", doctors.size());

        // Create 20 Patients with Users
        List<PatientData> patientsData = List.of(
            new PatientData("Aarav Sharma", "aarav.sharma@email.com", "MALE", LocalDate.of(1990, 5, 10), BloodGroupType.O_POSITIVE, "patient123"),
            new PatientData("Diya Patel", "diya.patel@email.com", "FEMALE", LocalDate.of(1995, 8, 20), BloodGroupType.A_POSITIVE, "patient123"),
            new PatientData("Dishant Verma", "dishant.verma@email.com", "MALE", LocalDate.of(1988, 3, 15), BloodGroupType.A_POSITIVE, "patient123"),
            new PatientData("Neha Iyer", "neha.iyer@email.com", "FEMALE", LocalDate.of(1992, 12, 1), BloodGroupType.AB_POSITIVE, "patient123"),
            new PatientData("Kabir Singh", "kabir.singh@email.com", "MALE", LocalDate.of(1993, 7, 11), BloodGroupType.O_POSITIVE, "patient123"),
            new PatientData("Riya Gupta", "riya.gupta@email.com", "FEMALE", LocalDate.of(1991, 4, 22), BloodGroupType.B_POSITIVE, "patient123"),
            new PatientData("Arjun Malhotra", "arjun.malhotra@email.com", "MALE", LocalDate.of(1989, 9, 5), BloodGroupType.A_NEGATIVE, "patient123"),
            new PatientData("Sanya Joshi", "sanya.joshi@email.com", "FEMALE", LocalDate.of(1994, 6, 18), BloodGroupType.O_NEGATIVE, "patient123"),
            new PatientData("Rohan Desai", "rohan.desai@email.com", "MALE", LocalDate.of(1996, 11, 30), BloodGroupType.B_NEGATIVE, "patient123"),
            new PatientData("Ananya Rao", "ananya.rao@email.com", "FEMALE", LocalDate.of(1997, 2, 14), BloodGroupType.AB_NEGATIVE, "patient123"),
            new PatientData("Karan Mehta", "karan.mehta@email.com", "MALE", LocalDate.of(1987, 8, 7), BloodGroupType.A_POSITIVE, "patient123"),
            new PatientData("Isha Chawla", "isha.chawla@email.com", "FEMALE", LocalDate.of(1998, 1, 25), BloodGroupType.O_POSITIVE, "patient123"),
            new PatientData("Vivek Agarwal", "vivek.agarwal@email.com", "MALE", LocalDate.of(1990, 10, 12), BloodGroupType.B_POSITIVE, "patient123"),
            new PatientData("Pooja Nair", "pooja.nair@email.com", "FEMALE", LocalDate.of(1992, 3, 8), BloodGroupType.A_POSITIVE, "patient123"),
            new PatientData("Rahul Khanna", "rahul.khanna@email.com", "MALE", LocalDate.of(1989, 7, 19), BloodGroupType.O_POSITIVE, "patient123"),
            new PatientData("Meera Shah", "meera.shah@email.com", "FEMALE", LocalDate.of(1995, 5, 3), BloodGroupType.AB_POSITIVE, "patient123"),
            new PatientData("Siddharth Kumar", "siddharth.kumar@email.com", "MALE", LocalDate.of(1993, 12, 28), BloodGroupType.B_NEGATIVE, "patient123"),
            new PatientData("Tanya Reddy", "tanya.reddy@email.com", "FEMALE", LocalDate.of(1996, 4, 15), BloodGroupType.A_NEGATIVE, "patient123"),
            new PatientData("Aditya Kapoor", "aditya.kapoor@email.com", "MALE", LocalDate.of(1991, 9, 21), BloodGroupType.O_NEGATIVE, "patient123"),
            new PatientData("Nisha Verma", "nisha.verma@email.com", "FEMALE", LocalDate.of(1994, 6, 6), BloodGroupType.B_POSITIVE, "patient123")
        );

        List<Patient> patients = patientsData.stream().map(patientData -> {
            User user = User.builder()
                    .username(patientData.email)
                    .password(passwordEncoder.encode(patientData.password))
                    .providerType(AuthProviderType.EMAIL)
                    .roles(Set.of(RoleType.PATIENT))
                    .build();
            user = userRepository.save(user);

            Patient patient = Patient.builder()
                    .name(patientData.name)
                    .email(patientData.email)
                    .gender(patientData.gender)
                    .birthDate(patientData.birthDate)
                    .bloodGroup(patientData.bloodGroup)
                    .user(user)
                    .build();
            return patientRepository.save(patient);
        }).toList();

        log.info("Created {} patients", patients.size());

        // Create 20 Appointments - assign patients to doctors
        List<AppointmentData> appointmentsData = List.of(
            new AppointmentData(doctors.get(0), patients.get(0), LocalDateTime.of(2025, 1, 15, 10, 0), "Regular heart checkup"),
            new AppointmentData(doctors.get(0), patients.get(1), LocalDateTime.of(2025, 1, 16, 11, 0), "Chest pain consultation"),
            new AppointmentData(doctors.get(1), patients.get(2), LocalDateTime.of(2025, 1, 17, 9, 30), "Skin rash treatment"),
            new AppointmentData(doctors.get(1), patients.get(3), LocalDateTime.of(2025, 1, 18, 14, 0), "Acne treatment"),
            new AppointmentData(doctors.get(2), patients.get(4), LocalDateTime.of(2025, 1, 19, 10, 30), "Knee pain consultation"),
            new AppointmentData(doctors.get(2), patients.get(5), LocalDateTime.of(2025, 1, 20, 15, 0), "Back pain treatment"),
            new AppointmentData(doctors.get(3), patients.get(6), LocalDateTime.of(2025, 1, 21, 11, 0), "Child vaccination"),
            new AppointmentData(doctors.get(3), patients.get(7), LocalDateTime.of(2025, 1, 22, 9, 0), "Pediatric consultation"),
            new AppointmentData(doctors.get(4), patients.get(8), LocalDateTime.of(2025, 1, 23, 13, 0), "Headache evaluation"),
            new AppointmentData(doctors.get(4), patients.get(9), LocalDateTime.of(2025, 1, 24, 10, 0), "Neurological examination"),
            new AppointmentData(doctors.get(5), patients.get(10), LocalDateTime.of(2025, 1, 25, 14, 30), "Cancer screening"),
            new AppointmentData(doctors.get(5), patients.get(11), LocalDateTime.of(2025, 1, 26, 11, 30), "Follow-up consultation"),
            new AppointmentData(doctors.get(6), patients.get(12), LocalDateTime.of(2025, 1, 27, 9, 0), "Mental health consultation"),
            new AppointmentData(doctors.get(6), patients.get(13), LocalDateTime.of(2025, 1, 28, 15, 0), "Therapy session"),
            new AppointmentData(doctors.get(7), patients.get(14), LocalDateTime.of(2025, 1, 29, 10, 0), "Gynecological checkup"),
            new AppointmentData(doctors.get(7), patients.get(15), LocalDateTime.of(2025, 1, 30, 12, 0), "Pregnancy consultation"),
            new AppointmentData(doctors.get(8), patients.get(16), LocalDateTime.of(2025, 2, 1, 9, 30), "Surgical consultation"),
            new AppointmentData(doctors.get(8), patients.get(17), LocalDateTime.of(2025, 2, 2, 14, 0), "Post-surgery follow-up"),
            new AppointmentData(doctors.get(9), patients.get(18), LocalDateTime.of(2025, 2, 3, 11, 0), "Ear infection treatment"),
            new AppointmentData(doctors.get(9), patients.get(19), LocalDateTime.of(2025, 2, 4, 13, 30), "Throat examination")
        );

        appointmentsData.forEach(appointmentData -> {
            Appointment appointment = Appointment.builder()
                    .appointmentTime(appointmentData.appointmentTime)
                    .reason(appointmentData.reason)
                    .doctor(appointmentData.doctor)
                    .patient(appointmentData.patient)
                    .build();
            appointmentRepository.save(appointment);
        });

        log.info("Created {} appointments", appointmentsData.size());
        log.info("Data initialization completed successfully!");
    }

    // Helper classes for data
    private record DoctorData(String name, String email, String specialization, String password) {}
    private record PatientData(String name, String email, String gender, LocalDate birthDate, BloodGroupType bloodGroup, String password) {}
    private record AppointmentData(Doctor doctor, Patient patient, LocalDateTime appointmentTime, String reason) {}
}

