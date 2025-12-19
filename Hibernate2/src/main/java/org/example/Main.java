package org.example;

import org.example.Usuario;
import org.example.HibernateUtil;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Crear usuario
        //crearUsuario("Juan Pérez", "juan@email.com", 25);
        //crearUsuario("María García", "maria@email.com", 30);
        //crearUsuario("Cristina", "cris@gmailcom", 45);
        //crearUsuario("Ramón López", "ramon@email.com", 28);

        // Leer usuarios
        listarUsuarios();

        // Actualizar usuario nombre
        actualizarUsuario(1L, "Juan Pérez Actualizado2");
        actualizarUsuario(6L, "Cristina Verdu3");

        // Actualizar usuario email
        //actualizarUsuarioEmail(6L, "crisverduj@gmail.com" );
        //actualizarUsuarioEmail(9L, "ramonlopez@email.com");

        listarUsuarios();

        // Eliminar usuario
        //eliminarUsuario(2L);

        // Cerrar SessionFactory
       HibernateUtil.shutdown();
    }

    // CREATE
    public static void crearUsuario(String nombre, String email, int edad) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Usuario usuario = new Usuario(nombre, email, edad);
            session.persist(usuario);

            transaction.commit();
            System.out.println("Usuario creado: " + usuario);
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // READ
    public static void listarUsuarios() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Usuario> usuarios = session.createQuery("FROM Usuario", Usuario.class).list();
            System.out.println("\n=== Lista de Usuarios ===");
            usuarios.forEach(System.out::println);
        }
    }

    // UPDATE
    public static void actualizarUsuario(Long id, String nuevoNombre) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Usuario usuario = session.get(Usuario.class, id);
            if (usuario != null) {
                usuario.setNombre(nuevoNombre);
                session.merge(usuario);
                System.out.println("Usuario actualizado: " + usuario);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
    public static void actualizarUsuarioEmail(Long id, String nuevoEmail) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Usuario usuario = session.get(Usuario.class, id);
            if (usuario != null) {
                usuario.setEmail(nuevoEmail);
                session.merge(usuario);
                System.out.println("Usuario actualizado: " + usuario);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }


    // DELETE
    public static void eliminarUsuario(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Usuario usuario = session.get(Usuario.class, id);
            if (usuario != null) {
                session.remove(usuario);
                System.out.println("Usuario eliminado con ID: " + id);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
}