package org.example.services;

import org.example.entities.Doctor;
import org.example.entities.Patient;
import org.example.entities.User;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ClinicClientApp {
    private final ClientService clientService;
    private final Scanner scanner;
    private User currentUser;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    //constructor
    public ClinicClientApp(ClientService clientService) {
        this.clientService = clientService;
        this.scanner = new Scanner(System.in);
        this.currentUser = null;
    }

    //afisarea meniului in functie de comanda ssi user
    public void run() {
        System.out.println("\n=== SISTEM DE MANAGEMENT CLINICA MEDICALA ===");
        System.out.println("Bine ati venit la clinica nostra!");

        while (true) {
            try {
                if (currentUser == null) {
                    showAuthMenu();
                } else {
                    if (currentUser instanceof Doctor) {
                        showDoctorMenu();
                    } else if (currentUser instanceof Patient) {
                        showPatientMenu();
                    }
                }
            } catch (Exception e) {
                System.err.println("Eroare: " + e.getMessage());
            }
        }
    }

    //meniul initial pentru toti userii
    private void showAuthMenu() throws IOException {
        System.out.println("\n=== MENIU AUTENTIFICARE ===");
        System.out.println("1. Login");
        System.out.println("2. Inregistrare Doctor");
        System.out.println("3. Inregistrare Pacient");
        System.out.println("4. Iesire");
        System.out.print("Alegeti optiunea: ");

        int choice = getIntInput();
        switch (choice) {
            case 1 -> handleLogin();
            case 2 -> handleDoctorRegistration();
            case 3 -> handlePatientRegistration();
            case 4 -> {
                System.out.println("La revedere, va mai asteptam si speram ca ati avut o experienta placuta!");
                System.exit(0);
            }
            default -> System.out.println("Optiune invalida, va rugam sa alegeti una din variantele date mai sus!");
        }
    }

    //meniul pentru doctori
    private void showDoctorMenu() throws IOException {
        System.out.println("\n=== MENIU DOCTOR ===");
        System.out.println("Bine ati venit, Dr. " + currentUser.getDisplayName());
        System.out.println("1. Vizualizare programari");
        System.out.println("2. Vizualizare programari pe data");
        System.out.println("3. Finalizare programare");
        System.out.println("4. Creare fisa medicala");
        System.out.println("5. Vizualizare istoric medical pacient");
        System.out.println("6. Creare reteta");
        System.out.println("7. Creare tratament");
        System.out.println("8. Vizualizare retete pacient");
        System.out.println("9. Vizualizare tratamente pacient");
        System.out.println("10. Logout");
        System.out.print("Alegeti optiunea: ");

        int choice = getIntInput();
        switch (choice) {
            case 1 -> viewDoctorAppointments();
            case 2 -> viewDoctorAppointmentsByDate();
            case 3 -> completeAppointment();
            case 4 -> createMedicalRecord();
            case 5 -> viewPatientMedicalHistory();
            case 6 -> createPrescription();
            case 7 -> createTreatment();
            case 8 -> viewPatientPrescriptions();
            case 9 -> viewPatientTreatments();
            case 10 -> logout();
            default -> System.out.println("Optiune invalida!");
        }
    }

    //meniu pacienti
    private void showPatientMenu() throws IOException {
        System.out.println("\n=== MENIU PACIENT ===");
        System.out.println("Bine ati venit, " + currentUser.getDisplayName());
        System.out.println("1. Programare consultatie");
        System.out.println("2. Vizualizare programari");
        System.out.println("3. Anulare programare");
        System.out.println("4. Vizualizare istoric medical");
        System.out.println("5. Vizualizare retete");
        System.out.println("6. Vizualizare tratamente");
        System.out.println("7. Vizualizare doctori");
        System.out.println("8. Vizualizare doctori pe specializare");
        System.out.println("9. Logout");
        System.out.print("Alegeti optiunea: ");

        int choice = getIntInput();
        switch (choice) {
            case 1 -> scheduleAppointment();
            case 2 -> viewPatientAppointments();
            case 3 -> cancelAppointment();
            case 4 -> viewMyMedicalHistory();
            case 5 -> viewMyPrescriptions();
            case 6 -> viewMyTreatments();
            case 7 -> viewAllDoctors();
            case 8 -> viewDoctorsBySpecialization();
            case 9 -> logout();
            default -> System.out.println("Optiune invalida!");
        }
    }

    //metoda pentru login
    private void handleLogin() throws IOException {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Nume complet (Ex: Ion Popescu): ");
        String name = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("email", email);
        params.put("name", name);

        //verificare tip user + mesaj daca comanda a reusit sau nu
        ClientService.ServerResponse response = clientService.sendCommand("login", params);
        if (response.isSuccess() && "USER".equals(response.getDataType())) {
            String[] userData = response.getData();

            // Parse user data: id|email|firstName|lastName|userType|createdAt|role|...
            if (userData.length >= 7) {
                String role = userData[6];

                if ("DOCTOR".equals(role)) {
                    currentUser = parseDoctor(userData);
                } else if ("PATIENT".equals(role)) {
                    currentUser = parsePatient(userData);
                }

                System.out.println("Login realizat cu succes!");
            } else {
                System.out.println("Login esuat: Invalid user data format");
            }
        } else {
            System.out.println("Login esuat: " + response.getMessage());
        }
    }

    //metoda pentru inregistrarea unui doctor + afisarile necesare + mesaj
    private void handleDoctorRegistration() throws IOException {
        System.out.println("\n=== INREGISTRARE DOCTOR ===");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Prenume: ");
        String firstName = scanner.nextLine();
        System.out.print("Nume: ");
        String lastName = scanner.nextLine();
        System.out.print("Specializare: ");
        String specialization = scanner.nextLine();
        System.out.print("Necesita trimitere (true/false): ");
        String requiresReferral = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("email", email);
        params.put("firstName", firstName);
        params.put("lastName", lastName);
        params.put("specialization", specialization);
        params.put("requiresReferral", requiresReferral);

        ClientService.ServerResponse response = clientService.sendCommand("register_doctor", params);
        if (response.isSuccess()) {
            System.out.println("Doctor inregistrat cu succes!");
        } else {
            System.out.println("Inregistrare esuata: " + response.getMessage());
        }
    }

    //metoda pentru inregistrarea unui pacient + afisari + mesaj
    private void handlePatientRegistration() throws IOException {
        System.out.println("\n=== INREGISTRARE PACIENT ===");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Prenume: ");
        String firstName = scanner.nextLine();
        System.out.print("Nume: ");
        String lastName = scanner.nextLine();
        System.out.print("Data nasterii (yyyy-MM-dd): ");
        String dateOfBirth = scanner.nextLine();
        System.out.print("Telefon: ");
        String phone = scanner.nextLine();
        System.out.print("Adresa: ");
        String address = scanner.nextLine();
        System.out.print("Alergii: ");
        String allergies = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("email", email);
        params.put("firstName", firstName);
        params.put("lastName", lastName);
        params.put("dateOfBirth", dateOfBirth);
        params.put("phone", phone);
        params.put("address", address);
        params.put("allergies", allergies);

        ClientService.ServerResponse response = clientService.sendCommand("register_patient", params);
        if (response.isSuccess()) {
            System.out.println("Pacient inregistrat cu succes!");
        } else {
            System.out.println("Inregistrare esuata: " + response.getMessage());
        }
    }

    //metoda pentru programare
    private void scheduleAppointment() throws IOException {
        System.out.println("\n=== PROGRAMARE CONSULTATIE ===");

        // afisarea tuturor doctorilor existenti
        viewAllDoctors();

        //alegerea doctoruilui dupa Id
        System.out.print("ID Doctor: ");
        String doctorId = scanner.nextLine();

        System.out.println("Introduceti data si ora programarii:");
        System.out.println("Format: yyyy-MM-dd HH:mm (ex: 2025-06-24 14:30)");
        System.out.print("Data si ora: ");
        String appointmentDateTime = scanner.nextLine();

        // Validarea datetime format si convertirea la server format
        String serverDateTime;
        try {
            LocalDateTime dateTime = LocalDateTime.parse(appointmentDateTime, dateTimeFormatter);
            // Convert to ISO format for server (yyyy-MM-ddTHH:mm:ss)
            serverDateTime = dateTime.toString();
        } catch (DateTimeParseException e) {
            System.out.println("Format invalid! Va rugam sa introduceti data si ora in formatul: yyyy-MM-dd HH:mm");
            System.out.println("Exemplu: 2025-06-24 14:30");
            return;
        }

        System.out.print("Aveti trimitere (true/false): ");
        String hasReferral = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", String.valueOf(currentUser.getId()));
        params.put("doctorId", doctorId);
        params.put("appointmentDate", serverDateTime);
        params.put("hasReferral", hasReferral);

        ClientService.ServerResponse response = clientService.sendCommand("schedule_appointment", params);
        if (response.isSuccess()) {
            System.out.println("Programare realizata cu succes!");
        } else {
            System.out.println("Programare esuata: " + response.getMessage());
        }
    }

    //metoda pentru vizualizarea programarilor
    private void viewPatientAppointments() throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_appointments", params);
        if (response.isSuccess()) {
            String[] appointments = response.getData();
            System.out.println("\n=== PROGRAMARILE MELE ===");
            if (appointments.length > 0) {
                for (String appointment : appointments) {
                    displayAppointment(appointment);
                }
            } else {
                System.out.println("Nu aveti programari.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda vizualizare programari de catre doctori
    private void viewDoctorAppointments() throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("doctorId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("get_doctor_appointments", params);
        if (response.isSuccess()) {
            String[] appointments = response.getData();
            System.out.println("\n=== PROGRAMARILE MELE ===");
            if (appointments.length > 0) {
                for (String appointment : appointments) {
                    displayAppointment(appointment);
                }
            } else {
                System.out.println("Nu aveti programari.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //vizualizare programari pe date de catre doctori
    private void viewDoctorAppointmentsByDate() throws IOException {
        System.out.print("Data (yyyy-MM-dd): ");
        String date = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("doctorId", String.valueOf(currentUser.getId()));
        params.put("date", date);

        ClientService.ServerResponse response = clientService.sendCommand("get_doctor_appointments_by_date", params);
        if (response.isSuccess()) {
            String[] appointments = response.getData();
            System.out.println("\n=== PROGRAMARI PE DATA " + date + " ===");
            if (appointments.length > 0) {
                for (String appointment : appointments) {
                    displayAppointment(appointment);
                }
            } else {
                System.out.println("Nu aveti programari pe aceasta data.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru anularea unei programari
    private void cancelAppointment() throws IOException {
        // First show user's appointments
        if (currentUser instanceof Patient) {
            viewPatientAppointments();
        } else {
            viewDoctorAppointments();
        }

        System.out.print("ID Programare de anulat: ");
        String appointmentId = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("appointmentId", appointmentId);
        params.put("userId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("cancel_appointment", params);
        if (response.isSuccess()) {
            System.out.println("Programare anulata cu succes!");
        } else {
            System.out.println("Anulare esuata: " + response.getMessage());
        }
    }

    //fializarea unei programari de catre un doctor
    private void completeAppointment() throws IOException {
        viewDoctorAppointments();

        System.out.print("ID Programare de finalizat: ");
        String appointmentId = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("appointmentId", appointmentId);
        params.put("doctorId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("complete_appointment", params);
        if (response.isSuccess()) {
            System.out.println("Programare finalizata cu succes!");
        } else {
            System.out.println("Finalizare esuata: " + response.getMessage());
        }
    }

    //metoda pentru fisa medicala + afisari + mesaj
    private void createMedicalRecord() throws IOException {
        System.out.println("\n=== CREARE FISA MEDICALA ===");
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();
        System.out.print("Diagnostic: ");
        String diagnosis = scanner.nextLine();
        System.out.print("Simptome: ");
        String symptoms = scanner.nextLine();
        System.out.print("Observatii: ");
        String notes = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);
        params.put("doctorId", String.valueOf(currentUser.getId()));
        params.put("diagnosis", diagnosis);
        params.put("symptoms", symptoms);
        params.put("notes", notes);

        ClientService.ServerResponse response = clientService.sendCommand("create_medical_record", params);
        if (response.isSuccess()) {
            System.out.println("Fisa medicala creata cu succes!");
        } else {
            System.out.println("Creare esuata: " + response.getMessage());
        }
    }

    //metoda vizualizare istoric pacient de catre doctor
    private void viewPatientMedicalHistory() throws IOException {
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_medical_history", params);
        if (response.isSuccess()) {
            String[] records = response.getData();
            System.out.println("\n=== ISTORIC MEDICAL ===");
            if (records.length > 0) {
                for (String record : records) {
                    displayMedicalRecord(record);
                }
            } else {
                System.out.println("Nu exista istoric medical.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru vizualizare istoric medical de catre pacient
    private void viewMyMedicalHistory() throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_medical_history", params);
        if (response.isSuccess()) {
            String[] records = response.getData();
            System.out.println("\n=== ISTORICUL MEU MEDICAL ===");
            if (records.length > 0) {
                for (String record : records) {
                    displayMedicalRecord(record);
                }
            } else {
                System.out.println("Nu aveti istoric medical.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru prescriptii
    private void createPrescription() throws IOException {
        System.out.println("\n=== CREARE RETETA ===");
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();
        System.out.print("Medicament: ");
        String medication = scanner.nextLine();
        System.out.print("Dozaj: ");
        String dosage = scanner.nextLine();
        System.out.print("Durata (ex: 7 zile): ");
        String duration = scanner.nextLine();
        System.out.print("Instructiuni: ");
        String instructions = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);
        params.put("doctorId", String.valueOf(currentUser.getId()));
        params.put("medication", medication);
        params.put("dosage", dosage);
        params.put("duration", duration);
        params.put("instructions", instructions);

        ClientService.ServerResponse response = clientService.sendCommand("create_prescription", params);
        if (response.isSuccess()) {
            System.out.println("Reteta creata cu succes!");
        } else {
            System.out.println("Creare esuata: " + response.getMessage());
        }
    }

    //metoda pentru crearea unui tratament
    private void createTreatment() throws IOException {
        System.out.println("\n=== CREARE TRATAMENT ===");
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();
        System.out.print("Nume tratament: ");
        String treatmentName = scanner.nextLine();
        System.out.print("Descriere: ");
        String description = scanner.nextLine();
        System.out.print("Durata (zile): ");
        String duration = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);
        params.put("doctorId", String.valueOf(currentUser.getId()));
        params.put("treatmentName", treatmentName);
        params.put("description", description);
        params.put("duration", duration);

        ClientService.ServerResponse response = clientService.sendCommand("create_treatment", params);
        if (response.isSuccess()) {
            System.out.println("Tratament creat cu succes!");
        } else {
            System.out.println("Creare esuata: " + response.getMessage());
        }
    }

    //metoda pentru ca doctorul sa vizualizeze prescriptiile unui pacient la alegere
    private void viewPatientPrescriptions() throws IOException {
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_prescriptions", params);
        if (response.isSuccess()) {
            String[] prescriptions = response.getData();
            System.out.println("\n=== RETETE PACIENT ===");
            if (prescriptions.length > 0) {
                for (String prescription : prescriptions) {
                    displayPrescription(prescription);
                }
            } else {
                System.out.println("Nu exista retete.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru ca un pacient sa isi vizualizeze prescriptiile
    private void viewMyPrescriptions() throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_prescriptions", params);
        if (response.isSuccess()) {
            String[] prescriptions = response.getData();
            System.out.println("\n=== RETETELE MELE ===");
            if (prescriptions.length > 0) {
                for (String prescription : prescriptions) {
                    displayPrescription(prescription);
                }
            } else {
                System.out.println("Nu aveti retete.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru ca un doctor sa vada tratametul unui pacient la alegere
    private void viewPatientTreatments() throws IOException {
        System.out.print("ID Pacient: ");
        String patientId = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("patientId", patientId);

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_treatments", params);
        if (response.isSuccess()) {
            String[] treatments = response.getData();
            System.out.println("\n=== TRATAMENTE PACIENT ===");
            if (treatments.length > 0) {
                for (String treatment : treatments) {
                    displayTreatment(treatment);
                }
            } else {
                System.out.println("Nu exista tratamente.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda pentru un pacient sa vada ce tratament are
    private void viewMyTreatments() throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("patientId", String.valueOf(currentUser.getId()));

        ClientService.ServerResponse response = clientService.sendCommand("get_patient_treatments", params);
        if (response.isSuccess()) {
            String[] treatments = response.getData();
            System.out.println("\n=== TRATAMENTELE MELE ===");
            if (treatments.length > 0) {
                for (String treatment : treatments) {
                    displayTreatment(treatment);
                }
            } else {
                System.out.println("Nu aveti tratamente.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda vizualizarea tuturor doctorilor din clinica
    private void viewAllDoctors() throws IOException {
        ClientService.ServerResponse response = clientService.sendCommand("get_doctors");
        if (response.isSuccess()) {
            String[] doctors = response.getData();
            System.out.println("\n=== TOTI DOCTORII ===");
            if (doctors.length > 0) {
                for (String doctor : doctors) {
                    displayDoctor(doctor);
                }
            } else {
                System.out.println("Nu exista doctori.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //metoda vizualizare doctori pe specializari
    private void viewDoctorsBySpecialization() throws IOException {
        System.out.print("Specializare: ");
        String specialization = scanner.nextLine();

        Map<String, String> params = new HashMap<>();
        params.put("specialization", specialization);

        ClientService.ServerResponse response = clientService.sendCommand("get_doctors_by_specialization", params);
        if (response.isSuccess()) {
            String[] doctors = response.getData();
            System.out.println("\n=== DOCTORI " + specialization.toUpperCase() + " ===");
            if (doctors.length > 0) {
                for (String doctor : doctors) {
                    displayDoctor(doctor);
                }
            } else {
                System.out.println("Nu exista doctori cu aceasta specializare.");
            }
        } else {
            System.out.println("Eroare: " + response.getMessage());
        }
    }

    //iesirea din meniul de doctor/pacient si revenirea la meniul principal
    private void logout() {
        currentUser = null;
        System.out.println("Logout realizat cu succes!");
    }

    // metode Helper pentru afisarea datelor
    private void displayAppointment(String appointment) {
        System.out.println(appointment);
    }

    private void displayMedicalRecord(String record) {
        System.out.println(record);
    }

    private void displayPrescription(String prescription) {
        System.out.println(prescription);
    }

    private void displayTreatment(String treatment) {
        System.out.println(treatment);
    }

    private void displayDoctor(String doctor) {
        System.out.println(doctor);
    }

    // metode Helper pentru parsing doctori
    private Doctor parseDoctor(String[] data) {
        Doctor doctor = new Doctor();
        doctor.setId(Long.parseLong(data[0]));
        doctor.setEmail(data[1]);
        doctor.setFirstName(data[2]);
        doctor.setLastName(data[3]);
        doctor.setSpecialization(data[4]);
        doctor.setRequiresReferral(Boolean.parseBoolean(data[5]));
        return doctor;
    }

    // metode Helper pentru parsing pacienti
    private Patient parsePatient(String[] data) {
        Patient patient = new Patient();
        patient.setId(Long.parseLong(data[0]));
        patient.setEmail(data[1]);
        patient.setFirstName(data[2]);
        patient.setLastName(data[3]);

        // prelucrarea celor mai probabaile variabile sa fie nule
        if (data.length > 6 && data[6] != null && !data[6].isEmpty()) {
            patient.setPhone(data[6]);
        }
        if (data.length > 7 && data[7] != null && !data[7].isEmpty()) {
            patient.setAddress(data[7]);
        }
        if (data.length > 8 && data[8] != null && !data[8].isEmpty()) {
            patient.setAllergies(data[8]);
        }

        return patient;
    }

    //returneaza un nr primit de la tastatura si returneaza -1 daca este introdus ceva gresit
    private int getIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
