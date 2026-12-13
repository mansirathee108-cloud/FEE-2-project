package com.oakridge;

import com.oakridge.dao.*;
import com.oakridge.model.*;
import com.oakridge.service.*;
import com.oakridge.util.TokenManager;

import java.util.List;
import java.util.Set;

public class IntegrationTest {
    public static void main(String[] args) {
        System.out.println("=== Starting Integration Tests ===\n");

        boolean allPassed = true;

        // Test 1: Database Pool
        allPassed &= testDatabasePool();

        // Test 2: UserDao
        allPassed &= testUserDao();

        // Test 3: AuthService
        allPassed &= testAuthService();

        // Test 4: SubmissionService
        allPassed &= testSubmissionService();

        // Test 5: FeedbackService
        allPassed &= testFeedbackService();

        // Test 6: AppointmentService
        allPassed &= testAppointmentService();

        // Test 7: PanicService
        allPassed &= testPanicService();

        // Test 8: StatsService
        allPassed &= testStatsService();

        // Test 9: TokenManager
        allPassed &= testTokenManager();

        // Test 10: ExportService
        allPassed &= testExportService();

        // Test 11: Report Hierarchy
        allPassed &= testReportHierarchy();

        System.out.println("\n=== Integration Tests " + (allPassed ? "PASSED" : "FAILED") + " ===");
        System.exit(allPassed ? 0 : 1);
    }

    private static boolean testDatabasePool() {
        try {
            System.out.println("Test 1: Database Pool...");
            DatabasePool pool = DatabasePool.getInstance();
            var conn = pool.getConnection();
            System.out.println("  Got connection: " + (conn != null));
            pool.releaseConnection(conn);
            System.out.println("  Released connection");
            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testUserDao() {
        try {
            System.out.println("Test 2: UserDao...");
            UserDao dao = new UserDao();

            User user = dao.findByUsername("mayor");
            System.out.println("  Found mayor: " + (user != null ? user.getUsername() : "null"));

            User auth = dao.authenticate("mayor", "WorldwidePersonality1");
            System.out.println("  Authenticated mayor: " + (auth != null ? auth.getUsername() : "null"));

            List<User> all = dao.findAll();
            System.out.println("  Total users: " + all.size());

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testAuthService() {
        try {
            System.out.println("Test 3: AuthService...");
            AuthService service = new AuthService();

            AuthService.AuthResult result = service.login("mayor", "WorldwidePersonality1");
            System.out.println("  Login mayor: token=" + (result.token != null ? "OK" : "NULL") + ", user=" + result.user.getUsername());

            Integer userId = service.validateToken(result.token);
            System.out.println("  Validate token: userId=" + userId);

            AuthService.AuthResult result2 = service.login("police", "WorldwidePersonality1");
            System.out.println("  Login police: " + result2.user.getUsername() + " (" + result2.user.getRole() + ")");

            AuthService.AuthResult result3 = service.login("restaurant", "WorldwidePersonality1");
            System.out.println("  Login restaurant: " + result3.user.getUsername() + " (" + result3.user.getRole() + ")");

            AuthService.AuthResult result4 = service.login("citizen", "WorldwidePersonality1");
            System.out.println("  Login citizen: " + result4.user.getUsername() + " (" + result4.user.getRole() + ")");

            service.logout(result.token);
            System.out.println("  Logout: OK");

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testSubmissionService() {
        try {
            System.out.println("Test 4: SubmissionService...");
            SubmissionService service = new SubmissionService();
            AuthService auth = new AuthService();

            AuthService.AuthResult authResult = auth.login("citizen", "WorldwidePersonality1");

            Submission s = service.create(authResult.user.getId(), "FIR Report", "Theft", "Test theft report");
            System.out.println("  Created submission: ID=" + s.getId());

            List<Submission> mayorSubs = service.getAll("MAYOR", 1);
            System.out.println("  MAYOR sees: " + mayorSubs.size() + " submissions");

            List<Submission> policeSubs = service.getAll("POLICE", 2);
            System.out.println("  POLICE sees: " + policeSubs.size() + " submissions");

            List<Submission> citizenSubs = service.getAll("CITIZEN", authResult.user.getId());
            System.out.println("  CITIZEN sees: " + citizenSubs.size() + " submissions");

            Set<String> sources = service.getUniqueSources();
            System.out.println("  Unique sources: " + sources);

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testFeedbackService() {
        try {
            System.out.println("Test 5: FeedbackService...");
            FeedbackService service = new FeedbackService();
            AuthService auth = new AuthService();

            AuthService.AuthResult authResult = auth.login("citizen", "WorldwidePersonality1");

            Feedback f = service.create(authResult.user.getId(), "Test Restaurant", 5, "Great food!", false);
            System.out.println("  Created feedback: ID=" + f.getId());

            List<Feedback> all = service.getAll(null);
            System.out.println("  All feedback: " + all.size());

            double avg = service.getAverageRating();
            System.out.println("  Average rating: " + avg);

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testAppointmentService() {
        try {
            System.out.println("Test 6: AppointmentService...");
            AppointmentService service = new AppointmentService();
            AuthService auth = new AuthService();

            AuthService.AuthResult authResult = auth.login("citizen", "WorldwidePersonality1");

            Appointment a = service.create(authResult.user.getId(), "Checkup", "2025-12-20", "Annual checkup");
            System.out.println("  Created appointment: ID=" + a.getId());

            List<Appointment> userApps = service.getByUserId(authResult.user.getId());
            System.out.println("  User appointments: " + userApps.size());

            List<Appointment> upcoming = service.getUpcoming(5);
            System.out.println("  Upcoming appointments: " + upcoming.size());

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testPanicService() {
        try {
            System.out.println("Test 7: PanicService...");
            PanicService service = new PanicService();
            AuthService auth = new AuthService();

            PanicState state = service.getPanicState();
            System.out.println("  Initial panic state: " + state.isPanicActive());

            AuthService.AuthResult mayorAuth = auth.login("mayor", "WorldwidePersonality1");
            state = service.setPanicState(true, "MAYOR", mayorAuth.user.getId());
            System.out.println("  MAYOR activates panic: " + state.isPanicActive());

            AuthService.AuthResult policeAuth = auth.login("police", "WorldwidePersonality1");
            state = service.setPanicState(false, "POLICE", policeAuth.user.getId());
            System.out.println("  POLICE deactivates panic: " + state.isPanicActive());

            try {
                AuthService.AuthResult citizenAuth = auth.login("citizen", "WorldwidePersonality1");
                service.setPanicState(true, "CITIZEN", citizenAuth.user.getId());
                System.out.println("  CITIZEN should fail but didn't!");
                return false;
            } catch (Exception e) {
                System.out.println("  CITIZEN correctly denied: " + e.getMessage());
            }

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testStatsService() {
        try {
            System.out.println("Test 8: StatsService...");
            StatsService service = new StatsService();

            Stats stats = service.getDashboardStats();
            System.out.println("  Dashboard stats: users=" + stats.getTotalUsers() + ", complaints=" + stats.getPendingComplaints());

            Stats safety = service.getSafetyIndex();
            System.out.println("  Safety index: score=" + safety.getTotalUsers() + ", status=" + safety.getPendingComplaints());

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testTokenManager() {
        try {
            System.out.println("Test 9: TokenManager...");
            TokenManager tm = new TokenManager();

            String token = tm.createToken(1);
            System.out.println("  Created token: " + token);

            boolean valid = tm.validateToken(token);
            System.out.println("  Token valid: " + valid);

            Integer userId = tm.getUserId(token);
            System.out.println("  Token userId: " + userId);

            tm.removeToken(token);
            valid = tm.validateToken(token);
            System.out.println("  After remove, valid: " + valid);

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testExportService() {
        try {
            System.out.println("Test 10: ExportService...");
            ExportService service = new ExportService();
            java.nio.file.Path tempDir = java.nio.file.Files.createTempDirectory("export");

            java.nio.file.Path subPath = tempDir.resolve("submissions.csv");
            service.exportSubmissionsToCsv(subPath);
            System.out.println("  Exported submissions to: " + subPath);

            java.nio.file.Path fbPath = tempDir.resolve("feedback.csv");
            service.exportFeedbackToCsv(fbPath);
            System.out.println("  Exported feedback to: " + fbPath);

            java.nio.file.Path apptPath = tempDir.resolve("appointments.csv");
            service.exportAppointmentsToCsv(apptPath);
            System.out.println("  Exported appointments to: " + apptPath);

            int imported = service.importSubmissionsFromCsv(subPath);
            System.out.println("  Imported submissions: " + imported);

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }

    private static boolean testReportHierarchy() {
        try {
            System.out.println("Test 11: Report Hierarchy...");
            SubmissionDao subDao = new SubmissionDao();
            List<Submission> subs = subDao.findAll();

            for (Submission s : subs) {
                com.oakridge.model.Report r = com.oakridge.model.Report.fromSubmission(s);
                System.out.println("  " + r.getType() + ": " + r.getText().substring(0, Math.min(30, r.getText().length())) + "...");
            }

            System.out.println("  PASSED\n");
            return true;
        } catch (Exception e) {
            System.out.println("  FAILED: " + e.getMessage() + "\n");
            e.printStackTrace();
            return false;
        }
    }
}