package com.example.vet_clinic;

import com.example.vet_clinic.entity.MedicalHistory;
import com.example.vet_clinic.entity.Owner;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.entity.Vet;
import com.example.vet_clinic.service.MedicalHistoryService;
import com.example.vet_clinic.service.OwnerService;
import com.example.vet_clinic.service.PetService;
import com.example.vet_clinic.service.VetService;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

/*@SpringBootApplication
public class VetClinicApplication {

    public static void main(String[] args) {
        SpringApplication.run(VetClinicApplication.class, args);
    }
}*/
public class VetClinicApplication {

    public static void main(String[] args) {

        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("com.example.vet_clinic");

        SessionFactory sessionFactory = context.getBean(SessionFactory.class);

        Session session = sessionFactory.openSession();

        PetService petService = context.getBean(PetService.class);
        MedicalHistoryService medicalHistoryService = context.getBean(MedicalHistoryService.class);
        VetService vetService = context.getBean(VetService.class);
        OwnerService ownerService = context.getBean(OwnerService.class);

        /*Vet vet1 = new Vet("Serega", "Terapevt");
        Vet vet2 = new Vet("Vitec", "Nevrolog");
        vetService.saveVet(vet1);
        vetService.saveVet(vet2);

        Pet pet1 = new Pet("dog", "Denchik", vet1);
        Pet pet2 = new Pet("cat", "Tolya", vet2);
        petService.savePet(pet1);
        petService.savePet(pet2);

        MedicalHistory medicalHistory1 = new MedicalHistory("Kashel", "Arbidol", pet1);
        MedicalHistory medicalHistory2 = new MedicalHistory("Sopli", "Strepsil", pet2);
        medicalHistoryService.saveMedicalHistory(medicalHistory1);
        medicalHistoryService.saveMedicalHistory(medicalHistory2);

        Owner owner1 = new Owner("Oleg", 34);
        Owner owner2 = new Owner("Genadi", 19);
        ownerService.saveOwner(owner1);
        ownerService.saveOwner(owner2);

        petService.addOwner(1L, 1L);
        petService.addOwner(1L, 2L);
        petService.addOwner(2L, 2L);

        Pet petCheck = petService.petFindById(1L);
        System.out.println(petCheck);*/

        session.close();

        /*session = sessionFactory.openSession();

        System.out.println("---------------------");
        vetService.findAll();
        System.out.println("---------------------");

        session.close();*/

        context.close();
    }

}
