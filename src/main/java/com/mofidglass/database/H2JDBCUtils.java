/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mofidglass.database;

import com.mofidglass.utils.EncryptUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;


 
public class H2JDBCUtils {
    
     private static final String jdbcUsername = "sa";
    // ارتباط با h2
     
    public static String fileReadLine(int linenumber ) throws FileNotFoundException, IOException{
            int line = 0;
            String currentLine;
            String mypath = System.getProperty("user.home");
            File file = new File(mypath+"/ConnectionString.jar");
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            while ((currentLine = br.readLine())!=null){
                line ++;
                if (linenumber == line){
                    return currentLine;
                }
            }
            return null;
    } 
    public static Connection getConnection() throws SQLException {
            Connection connection = null;
         try{   
           connection = DriverManager.getConnection( getJdbc(), jdbcUsername, getJdbcPassword());
        } catch (SQLException | IOException e) {
            JOptionPane.showMessageDialog(null, "خطا در برقراری ارتباط با پایگاه داده");
        }
        return connection;
    }
   
    
   public static String getJdbc() throws IOException {
           String myConnectionString;
           if (fileReadLine(2).equals("")){
                myConnectionString  =  "jdbc:h2:tcp://"
                                        + EncryptUtils.decrypt(fileReadLine(1))    // آی پی
                                        +"/~/"
                                        + EncryptUtils.decrypt(fileReadLine(3))   //بانک اطلاعاتی
                                        +";auto_server=true";
           }else{
                myConnectionString  =  "jdbc:h2:tcp://"
                                        + EncryptUtils.decrypt(fileReadLine(1))    // آی پی
                                        + ":"
                                        + EncryptUtils.decrypt(fileReadLine(2))   // شماره پورت
                                        + "/~/"
                                        + EncryptUtils.decrypt(fileReadLine(3))   // نام دیتابیس
                                        +";auto_server=true";
           }
           return myConnectionString;
   }
   
   public static String getJdbcPassword() throws IOException {
           String myPassword =  EncryptUtils.decrypt(fileReadLine(4));
           return myPassword;
   }
                
   public static void printSQLException(SQLException ex) {
        for (Throwable e : ex) {
            if (e instanceof SQLException) {
                e.printStackTrace(System.err);
                System.err.println("SQLState: " + ((SQLException) e).getSQLState());
                System.err.println("Error Code: " + ((SQLException) e).getErrorCode());
                System.err.println("Message: " + e.getMessage());
                Throwable t = ex.getCause();
                while (t != null) {
                    System.out.println("Cause: " + t);
                    t = t.getCause();
                }
            }
        }
    }
}
