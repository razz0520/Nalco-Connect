// IMPORTANT: This is a one-time migration script.
// Run this once against a staging/test Firebase project first, verify the results, 
// then run against the production Firebase project. Once completed, this script 
// should be archived and not left as live app logic.

const admin = require('firebase-admin');
// Initialize Firebase Admin SDK
// You must provide your own serviceAccountKey.json for the target project
const serviceAccount = require('./serviceAccountKey.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();
const auth = admin.auth();

// TODO: User needs to confirm the source of the real employee roster.
// For now, using the demo data from CentralizedBackendRepository.
const demoEmployees = [
    {
        employeeId: "E001",
        password: "Nalco@password1", // From CentralizedBackendRepository.userPasswords
        name: "Rahul Sharma",
        role: "EMPLOYEE",
        designation: "Field Technician",
        department: "Maintenance",
        geofenceCenter: { lat: 20.8444, lng: 85.1511 }, // Angul Smelter
        preferredLanguage: "EN"
    },
    {
        employeeId: "M001",
        password: "Nalco@password1",
        name: "Priya Das",
        role: "MANAGER",
        designation: "Operations Head",
        department: "Operations",
        geofenceCenter: { lat: 22.8466, lng: 86.2022 }, // Mines
        preferredLanguage: "OR"
    },
    {
        employeeId: "A001",
        password: "Nalco@password1",
        name: "Vikram Singh",
        role: "ADMIN",
        designation: "System Administrator",
        department: "IT",
        geofenceCenter: { lat: 20.2961, lng: 85.8245 }, // Bhubaneswar HQ
        preferredLanguage: "EN"
    }
];

async function migrateEmployees() {
    for (const emp of demoEmployees) {
        try {
            const email = `${emp.employeeId.toLowerCase()}@nalco.internal`;
            
            // 1. Create Firebase Auth User
            const userRecord = await auth.createUser({
                email: email,
                password: emp.password,
                displayName: emp.name
            });
            
            console.log(`Successfully created auth user for ${emp.employeeId}: ${userRecord.uid}`);
            
            // 2. Write profile to Firestore
            await db.collection('users').doc(userRecord.uid).set({
                employeeId: emp.employeeId,
                name: emp.name,
                role: emp.role,
                designation: emp.designation,
                department: emp.department,
                geofenceCenter: emp.geofenceCenter,
                preferredLanguage: emp.preferredLanguage
            });
            
            console.log(`Successfully wrote profile to Firestore for ${emp.employeeId}`);
            
        } catch (error) {
            console.error(`Failed to migrate ${emp.employeeId}:`, error);
        }
    }
}

migrateEmployees().then(() => {
    console.log("Migration script finished.");
    process.exit(0);
}).catch(err => {
    console.error("Migration script failed:", err);
    process.exit(1);
});
