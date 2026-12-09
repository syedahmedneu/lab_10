package com.mycompany.lab_10.dao;

/**
 * Bundle of every DAO plus the unit of work, handed to the services.
 *
 * @param enterprises   enterprise DAO
 * @param users         user DAO
 * @param patients      patient DAO
 * @param slots         slot DAO
 * @param leaves        leave DAO
 * @param appointments  appointment DAO
 * @param payments      payment DAO
 * @param equipment     equipment DAO
 * @param reports       equipment report DAO
 * @param notifications notification DAO
 * @param unitOfWork    atomic execution
 * @author syedahmed
 * @version 1.0
 */
public record Repositories(EnterpriseDao enterprises, UserDao users, PatientDao patients, SlotDao slots,
        LeaveDao leaves, AppointmentDao appointments, PaymentDao payments, EquipmentDao equipment,
        EquipmentReportDao reports, NotificationDao notifications, UnitOfWork unitOfWork) {
}
