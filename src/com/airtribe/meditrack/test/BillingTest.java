
package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.factory.BillFactory;
import com.airtribe.meditrack.strategy.*;


public class BillingTest {


    private static void testFactory() {

    BillFactory factory = new BillFactory();

    Bill b = factory.create(
            "CONSULTATION",
            "B003",
            "Aditya",
            500,
            0.18
    );

    System.out.println(b.getBillType());

    System.out.println(
        b.generateBill(new StandardBilling())
    );
}

    public static void main(String[] args) {

        Bill bill = new ConsultationBill(
                "B001",
                "Amit",
                500,
                0.18
        );

        BillingStrategy standard = new StandardBilling();
        BillingStrategy insurance = new InsuranceBilling();
        BillingStrategy senior = new SeniorCitizenBilling();

        System.out.println("STANDARD BILL");
        System.out.println(bill.generateBill(standard));

        System.out.println("\nINSURANCE BILL");
        System.out.println(bill.generateBill(insurance));

        System.out.println("\nSENIOR CITIZEN BILL");
        System.out.println(bill.generateBill(senior));

        Bill emergency = new EmergencyBill(
                "B002", "Rahul", 1000, 0.18
        );

        System.out.println("\nEMERGENCY BILL");
        System.out.println(
                emergency.generateBill(standard)
        );

        testFactory();
    }
}
