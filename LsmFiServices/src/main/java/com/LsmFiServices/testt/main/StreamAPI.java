package com.LsmFiServices.testt.main;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.LsmFiServices.testt.pojo.Employee;
import com.LsmFiServices.testt.pojo.Student;

public class StreamAPI {
    List<Integer> listInts = Arrays.asList(10, 15, 8, 49, 25, 98, 32, 25, 98, 32);
    static List<Employee> listEmp = Arrays.asList(new Employee(1, "Bharat", 25000.00, "Male"),
	    new Employee(2, "Nitesh", 75000.00, "Male"), new Employee(3, "Shraddha", 40000.00, "Female"),
	    new Employee(4, "Humera", 50000.00, "Female"), new Employee(5, "Lakhan", 56000.00, "Male"),
	    new Employee(6, "Nita", 15000.00, "Female"), new Employee(7, "Sanket", 115000.00, "Male"));

    static List<Student> studentList = Arrays.asList(
//	    new Student(id, firstName, lastName, age, gender, departmantName, joinedYear, city, rank)
	    new Student(1, "Rohit", "Mall", 30, "Male", "Mechanical Engineering", 2015, "Mumbai", 122),
	    new Student(2, "Pulkit", "Singh", 56, "Male", "Computer Engineering", 2018, "Delhi", 67),
	    new Student(3, "Ankita", "Patil", 25, "Female", "Mechanical Engineering", 2019, "Kerala", 164),
	    new Student(4, "Satish Ray", "Malaghan", 30, "Male", "Mechanical Engineering", 2014, "Kerala", 26),
	    new Student(5, "Roshan", "Mukd", 23, "Male", "Biotech Engineering", 2022, "Mumbai", 12),
	    new Student(6, "Chetan", "Star", 24, "Male", "Mechanical Engineering", 2023, "Karnataka", 90),
	    new Student(7, "Arun", "Vittal", 26, "Male", "Electronics Engineering", 2014, "Karnataka", 324),
	    new Student(8, "Nam", "Dev", 31, "Male", "Computer Engineering", 2014, "Karnataka", 433),
	    new Student(9, "Sonu", "Shankar", 27, "Female", "Computer Engineering", 2018, "Karnataka", 7),
	    new Student(10, "Shubham", "Pandey", 26, "Male", "Instrumentation Engineering", 2017, "Mumbai", 98));

    public static void main(String[] args) {
	
	

//	StreamAPI api = new StreamAPI();O
//	List<Employee> listEmp = api.getEmpList();
//	List<Integer> listInts = api.getListOfInts();

//		System.out.println(listEmp.stream().filter(g -> g.getGender().equalsIgnoreCase("Female"))
//				.sorted((o1, o2) -> Double.compare(o1.getSalary(), o2.getSalary())).skip(2).findFirst().get());
//		System.out.println(listEmp.stream().filter(m -> m.getGender().equalsIgnoreCase("Female"))
//				.sorted((o1, o2) -> Double.compare(o2.getSalary(), o1.getSalary())).skip(1).findFirst().get());

	System.out.println(listEmp.stream().sorted((o1, o2) -> Double.compare(o1.getSalary(), o2.getSalary())).skip(1)
		.findFirst().get());

//		listEmp.stream().filter(j -> j.getGender().equals("Female")).map(g -> g.getSalary() + (g.getSalary() * 0.2));
//		System.out.println(listEmp);

//	System.out.println("find emp whose salary is greater than 40000");
//	listEmp.stream().filter(h -> h.getSalary() >= 40000).forEach(System.out::println);
//
//	System.out.println("find emp whose ids are odd");
//	listEmp.stream().filter(d -> d.getId() % 2 != 0).forEach(System.out::println);
//
	System.out.println("find name of female emp whose salary is exact 50000 ");
	listEmp.stream().filter(y -> y.getGender().equalsIgnoreCase("Female")).filter(h -> h.getSalary() == 50000)
		.forEach(emp -> System.out.println("That female emp is :: " + emp.getName()));

//	System.out.println("find emp count whose salary is greater than 50000");
//	System.out.println(listEmp.stream().filter(fil -> fil.getSalary() > 50000).count());

//	System.out.println("find evene nums");
//	listInts.stream().filter(h->h%2 ==0).forEach(System.out::println);

//	System.out.println("Given a list of integers, find out all the numbers starting with 1 using Stream functions");
//	listInts.stream().map(g->String.valueOf(g)).filter(f->f.startsWith("1")).forEach(System.out::println);

//	System.out.println("How to find duplicate elements in a given integers list in java using Stream functions");
//	Set<Integer> set = new HashSet<>();
//	listInts.stream().filter(h->!set.add(h)).forEach(System.out::println);

//	System.out.println("Given the list of integers, find the first element of the list using Stream functions");
//	System.out.println(listInts.stream().findFirst().get());

//	System.out.println("Given a list of integers, find the total number of elements present in the list using Stream functions");
//	System.out.println(listInts.stream().count());
//	System.out.println(listInts.size());

//	System.out.println("Given a list of integers, find the maximum value element present in it using Stream functions");
//	System.out.println(listInts.stream().max(Integer::compare).get());

//	System.out.println("1- Find list of students whose first name starts with alphabet A");
//	List<Student> stud = studentList.stream().filter(f -> f.getFirstName().startsWith("A")).collect(Collectors.toList());
//	System.out.println("stud-->" + stud);

//	System.out.println("2- Group The Student By Department Names");
//	Map<String, List<Student>> stud = studentList.stream().collect(Collectors.groupingBy(Student::getDepartmantName));
//	System.out.println("stud-->" + stud);

//	System.out.println("3- FInd The Student Whose Department Name is Mechanical Engineering");
//	studentList.stream().filter(f -> f.getDepartmantName().equalsIgnoreCase("Mechanical Engineering")).forEach(System.out::println);

	int i = studentList.stream().mapToInt(h -> h.getAge()).max().getAsInt();

	System.out.println("Max age of student : " + i);
	List<Integer> listInts = Arrays.asList(10, 15, 8, 49, 25, 98, 32, 25, 98, 32, 32, 98, 15);
//	listInts.stream().filter(g->g+)

	System.out.println(LocalDateTime.now());
	Set<Integer> newList = new HashSet<>();

	for (int k = 0; k < listInts.size(); k++) {
	    long occ = Collections.frequency(listInts, listInts.get(k));
	    if (occ == 1) {
		newList.add(listInts.get(k));
	    }
	}

	listInts.stream().filter(h -> Collections.frequency(listInts, h) == 1).forEach(System.out::println);
	System.out.println(newList);
	
	
	
	int [] a1 = {1,2,3,4};
	int  [] a2 = {5,6,7,8,9};
	int [] a3 =new int[a1.length+a2.length];
	System.arraycopy(a1, 0, a3, 0, a1.length);
	System.arraycopy(a2, 0, a3, a1.length, a2.length);
	System.out.println(Arrays.toString(a3));
	
    }
}
