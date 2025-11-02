package jobportal;
import java.util.*;
import java.io.*;
class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}

public class JobPortalApp {
	 public static final int PART_TIME_MIN_AGE = 16;

	public static void main(String[] args) {
		 System.out.println("======================================");
	        System.out.println("  Welcome to Intelligent Job Portal  ");
	        System.out.println("======================================\n");

	        Scanner sc = new Scanner(System.in);
	        String name = "";

	        try {
	            System.out.print("Enter your name: ");
	            name = sc.nextLine().trim();

	            System.out.print("Enter your age: ");
	            int age = sc.nextInt();
	            sc.nextLine(); // consume newline

	            if (age < 0 || age > 60)
	                throw new InvalidAgeException("Age must be between 0 and 60.");

	            System.out.print("Enter your highest qualification (e.g., 10th, Intermediate, Degree, B.Tech): ");
	            String qualification = sc.nextLine().trim();

	            User user = new User(name, age, qualification);

	            JobStore store = new JobStore();

	            // Multithreading demonstration
	            Thread govThread = new Thread(() -> store.loadGovernmentJobs());
	            Thread partThread = new Thread(() -> store.loadPartTimeJobs());

	            govThread.start();
	            partThread.start();

	            System.out.print("\nFetching jobs");
	            while (govThread.isAlive() || partThread.isAlive()) {
	                System.out.print(".");
	                try { Thread.sleep(400); } catch (InterruptedException e) {}
	            }

	            System.out.println("\n\nAll jobs loaded successfully.\n");

	            List<Job> eligibleJobs = store.findEligibleJobs(user);
	            if (eligibleJobs.isEmpty()) {
	                System.out.println("Sorry " + user.getName() + ", no eligible jobs found.");
	            } else {
	                System.out.println("Hello " + user.getName() + "! Here are your eligible jobs:\n");
	                int i = 1;
	                for (Job j : eligibleJobs) {
	                    System.out.println("------------------------------------------");
	                    System.out.printf("%d. %s\n", i++, j.getTitle());
	                    System.out.printf("   Type         : %s\n", j.getJobType());
	                    System.out.printf("   Min. Age     : %d\n", j.getMinAge());
	                    System.out.printf("   Qualification: %s\n", j.getQualification());
	                    System.out.printf("   Salary       : ₹%.2f per month\n", j.getSalary());

	                    if (j instanceof PartTimeJob) {
	                        System.out.printf("   Contact Info : %s\n", ((PartTimeJob) j).getContact());
	                    }

	                    System.out.println("------------------------------------------\n");
	                }
	            }

	        } catch (InputMismatchException ime) {
	            System.out.println("\n❌ Invalid input! Please enter a number for age.");
	        } catch (InvalidAgeException iae) {
	            System.out.println("\n❌ " + iae.getMessage());
	        } catch (Exception e) {
	            System.out.println("\n⚠️ Unexpected error: " + e.getMessage());
	        } finally {
	            sc.close();
	            System.out.println("\nThank you for using Intelligent Job Portal!");
	        }
	    }
	}

	// User class
	class User {
	    private String name;
	    private int age;
	    private String qualification;

	    public User(String name, int age, String qualification) {
	        this.name = name;
	        this.age = age;
	        this.qualification = qualification;
	    }

	    public String getName() { return name; }
	    public int getAge() { return age; }
	    public String getQualification() { return qualification; }
	}

	// Interface
	interface Displayable {
	    void displaySummary();
	}

	// Base Job class
	class Job implements Displayable {
	    private String title;
	    private int minAge;
	    private String qualification;
	    private double salary;
	    private String jobType;

	    public Job(String title, int minAge, String qualification, double salary, String jobType) {
	        this.title = title;
	        this.minAge = minAge;
	        this.qualification = qualification;
	        this.salary = salary;
	        this.jobType = jobType;
	    }

	    public String getTitle() { return title; }
	    public int getMinAge() { return minAge; }
	    public String getQualification() { return qualification; }
	    public double getSalary() { return salary; }
	    public String getJobType() { return jobType; }

	    public boolean isEligible(User user) {
	        boolean qualMatch = user.getQualification().equalsIgnoreCase(qualification)
	                || user.getQualification().toLowerCase().contains(qualification.toLowerCase());
	        return user.getAge() >= minAge && qualMatch;
	    }

	    @Override
	    public void displaySummary() {
	        System.out.println(title + " | Age: " + minAge + " | Qual: " + qualification + " | Salary: ₹" + salary);
	    }
	}

	// Government job class
	class GovernmentJob extends Job {
	    public GovernmentJob(String title, int minAge, String qualification, double salary) {
	        super(title, minAge, qualification, salary, "Government");
	    }
	}

	// Part-time job class
	class PartTimeJob extends Job {
	    private String contact;

	    public PartTimeJob(String title, int minAge, String qualification, double salary, String contact) {
	        super(title, minAge, qualification, salary, "Part-Time");
	        this.contact = contact;
	    }

	    public String getContact() { return contact; }
	}

	// JobStore class (handles all jobs)
	class JobStore {
	    private List<Job> allJobs = new ArrayList<>();

	    public void loadGovernmentJobs() {
	        try { Thread.sleep(400); } catch (InterruptedException e) {}
	        allJobs.add(new GovernmentJob("NCDS Officer", 18, "Degree", 50000));
	        allJobs.add(new GovernmentJob("Railway Clerk", 18, "Intermediate", 35000));
	        allJobs.add(new GovernmentJob("Municipality Assistant", 18, "Degree", 30000));
	    }

	    public void loadPartTimeJobs() {
	        try { Thread.sleep(300); } catch (InterruptedException e) {}
	        allJobs.add(new PartTimeJob("Online Tutor (PT)", 16, "Intermediate", 15000, "https://tutorindia.com"));
	        allJobs.add(new PartTimeJob("Store Helper (PT)", 16, "10th Pass", 8000, "Call: +91 9876543210"));
	        allJobs.add(new PartTimeJob("Data Entry Assistant (PT)", 16, "Intermediate", 12000, "https://freelancer.in/jobs"));
	    }

	    public List<Job> findEligibleJobs(User user) {
	        List<Job> result = new ArrayList<>();
	        for (Job j : allJobs) {
	            if (j.getJobType().equalsIgnoreCase("Part-Time") && user.getAge() < JobPortalApp.PART_TIME_MIN_AGE)
	                continue;
	            if (j.isEligible(user)) result.add(j);
	        }
	        return result;
	}

}
