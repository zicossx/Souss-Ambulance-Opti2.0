package com.souss.ambulanceopti;

import com.souss.ambulanceopti.model.Patient;
import com.souss.ambulanceopti.repository.PatientRepository;
import java.util.List;

public class TestDB {
    public static void main(String[] args) throws Exception {
        PatientRepository pr = new PatientRepository();
        List<Patient> list = pr.findAll();
        if (list.isEmpty()) {
            System.out.println("NO_PATIENTS");
        } else {
            System.out.println("PATIENT_ID: " + list.get(0).getId());
        }
    }
}
