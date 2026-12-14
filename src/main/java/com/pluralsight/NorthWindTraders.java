package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.Scanner;

public class NorthWindTraders {

    //Add main method
    public static void main(String[] args) {
        //Create datesource
        BasicDataSource dataSource = new BasicDataSource();

        //Set the url
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername(System.getenv("DB_USER"));
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        Scanner sc = new Scanner(System.in);

        try(
                Connection connection = dataSource.getConnection()
        ){
            while(true){
                System.out.println("What do you want to do? \n" +
                        "1) Display All Products \n" +
                        "2) Display All Customers \n" +
                        "3) Display All Categories \n" +
                        "4) Display By Product Id \n" +
                        "0) Exit");

                switch(sc.nextInt()){
                    case 1 -> displayAllProducts(connection);
                    case 2 -> displayAllCustomers(connection);
                    case 3 -> displayAllCategories(connection);
                    case 4 -> displayByCategoryId(connection);
                    case 0 -> {
                        System.out.println("Goodbye!");
                        System.exit(0);
                    }
                }
            }
        } catch (Exception e) {

            System.out.println(e.getMessage());
        }

    }

    public static void displayAllProducts(Connection connection){

        String sql = """
                Select
                    productID,
                    productName,
                    unitPrice,
                    unitsInStock
                From
                    Products""";

        try(
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the products: " + e.getMessage() );
        }
    }

    //this method will be used in the displayMethods to actually print the results to the screen
    public static void printResults(ResultSet results) throws SQLException {
        //get the meta data so we have access to the field names
        ResultSetMetaData metaData = results.getMetaData();
        //get the number of rows returned
        int columnCount = metaData.getColumnCount();

        //this is looping over all the results from the DB
        while(results.next()){

            //loop over each column in the rown and display the data
            for (int i = 1; i <= columnCount; i++) {
                //gets the current colum name
                String columnName = metaData.getColumnName(i);
                //get the current column value
                String value = results.getString(i);
                //print out the column name and column value
                System.out.println(columnName + ": " + value + " ");
            }

            //print an empty line to make the results prettier
            System.out.println();

        }

    }

    public static void displayAllCustomers(Connection connection){

        String sql = """
                Select
                    ContactName,
                    CompanyName,
                    City,
                    Country,
                    Phone
                From
                    Customers
                ORDER BY 
                    Country""";

        try(
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the products: " + e.getMessage() );
        }
    }

    public static void displayAllCategories(Connection connection){

        String sql = """
                Select
                    categoryID,
                    CategoryName
                From
                    Categories
                ORDER BY 
                    CategoryId""";

        try(
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet resultSet = stmt.executeQuery()
        ) {

            //print results
            printResults(resultSet);

        } catch (SQLException e) {
            System.out.println("Can't get all the products: " + e.getMessage() );
        }
    }

    public static void displayByCategoryId(Connection connection){

        Scanner scanner = new Scanner(System.in);

        System.out.println("Please enter categoryId");
        int userInput = scanner.nextInt();

        String sql = """
                Select
                ProductId,
                ProductName,
                UnitPrice,
                UnitsInStock
                From
                products
                Where
                categoryId = ?
                """;


        try(
                PreparedStatement stmt = connection.prepareStatement(sql);

        )
        {stmt.setInt(1,userInput);


            try(
                    //print results
                    ResultSet resultSet = stmt.executeQuery()
                    ){printResults(resultSet);

            } catch (SQLException e) {
                System.out.println("Error printing products" + e.getMessage());
            }


        } catch (SQLException e) {
            System.out.println("Can't get all the products: " + e.getMessage() );
        }
    }
}
