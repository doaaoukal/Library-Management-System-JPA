/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import config.JPAUtil;
import dao.BookDAO;
import dao.BorrowDAO;
import dao.StudentDAO;
import models.Book;
import models.Borrow;
import models.Student;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleLongProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javax.persistence.EntityManager;

public class LibraryController implements Initializable {

    @FXML private ComboBox<Book> booksCombobox;
    @FXML private ComboBox<Student> studentsCombobox;
    @FXML private DatePicker borrowDate;
    @FXML private DatePicker returnDate;
    @FXML private CheckBox status;

    @FXML private TableView<Borrow> table;
    @FXML private TableColumn<Borrow, Long> borrowIdTC;
    @FXML private TableColumn<Borrow, Long> bookIdTC;
    @FXML private TableColumn<Borrow, Long> studentIdTC;
    @FXML private TableColumn<Borrow, LocalDate> borrowDateTC;
    @FXML private TableColumn<Borrow, LocalDate> returnDateTC;
    @FXML private TableColumn<Borrow, String> statusTC;

    private final BookDAO bookDAO = new BookDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadDatabaseData();
    }

    private void setupTableColumns() {
        borrowIdTC.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        bookIdTC.setCellValueFactory(cellData -> 
            new SimpleLongProperty(cellData.getValue().getBook().getId()).asObject());
            
        studentIdTC.setCellValueFactory(cellData -> 
            new SimpleLongProperty(cellData.getValue().getStudent().getId()).asObject());
            
        borrowDateTC.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateTC.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        statusTC.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadDatabaseData() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Book> books = em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
            List<Student> students = em.createQuery("SELECT s FROM Student s", Student.class).getResultList();
            List<Borrow> borrows = em.createQuery("SELECT br FROM Borrow br", Borrow.class).getResultList();

            booksCombobox.setItems(FXCollections.observableArrayList(books));
            studentsCombobox.setItems(FXCollections.observableArrayList(students));
            table.setItems(FXCollections.observableArrayList(borrows));
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private void handleBorrowAction() {
        Book selectedBook = booksCombobox.getValue();
        Student selectedStudent = studentsCombobox.getValue();
        LocalDate bDate = borrowDate.getValue();
        LocalDate rDate = returnDate.getValue();

        if (selectedBook != null && selectedStudent != null && bDate != null) {
            Borrow borrowObj = new Borrow();
            borrowObj.setBook(selectedBook);
            borrowObj.setStudent(selectedStudent);
            borrowObj.setBorrowDate(bDate);
            borrowObj.setReturnDate(rDate);
            borrowObj.setStatus(status.isSelected() ? "Returned" : "Borrowed");

            borrowDAO.save(borrowObj); 
            
            showNotification(Alert.AlertType.INFORMATION, "نجاح", "تم حفظ عملية الإعارة بنجاح!");
            loadDatabaseData(); 
            clearFormFields();
        } else {
            showNotification(Alert.AlertType.WARNING, "خطأ في المدخلات", "الرجاء اختيار الكتاب، الطالب وتاريخ الإعارة.");
        }
    }

    private void handleDeleteAction() {
        Borrow selectedBorrow = table.getSelectionModel().getSelectedItem();
        if (selectedBorrow != null) {
            EntityManager em = JPAUtil.getEntityManager();
            try {
                em.getTransaction().begin();
                Borrow managedBorrow = em.merge(selectedBorrow);
                em.remove(managedBorrow); 
                em.getTransaction().commit();
                
                showNotification(Alert.AlertType.INFORMATION, "تم الحذف", "تم حذف السجل بنجاح.");
                loadDatabaseData();
            } catch (Exception e) {
                if (em.getTransaction().isActive()) em.getTransaction().rollback();
                e.printStackTrace();
            } finally {
                em.close();
            }
        } else {
            showNotification(Alert.AlertType.WARNING, "خطأ في الاختيار", "الرجاء تحديد سجل من الجدول أولاً لحذفه.");
        }
    }

    private void clearFormFields() {
        booksCombobox.setValue(null);
        studentsCombobox.setValue(null);
        borrowDate.setValue(null);
        returnDate.setValue(null);
        status.setSelected(false);
    }

    private void showNotification(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    
    @FXML
    private void viewHandle(ActionEvent event) {
        loadDatabaseData();
    }

    @FXML
    private void borrowHandle(ActionEvent event) {
        handleBorrowAction();
    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        handleDeleteAction();
    }

    @FXML
    private void returnHandle(ActionEvent event) {
        Borrow selectedBorrow = table.getSelectionModel().getSelectedItem();
        if (selectedBorrow != null) {
            status.setSelected(true);
            handleBorrowAction();
        } else {
            showNotification(Alert.AlertType.WARNING, "تنبيه", "الرجاء تحديد سجل لتعديل حالته إلى مسترجع.");
        }
    }

    @FXML
    private void borrowedBooksHandle(ActionEvent event) {
        showNotification(Alert.AlertType.INFORMATION, "بحث", "ميزة عرض الكتب المعارة فقط.");
    }

    @FXML
    private void searchbyIds(ActionEvent event) {
        showNotification(Alert.AlertType.INFORMATION, "بحث", "ميزة البحث بواسطة المعرفات.");
    }
}