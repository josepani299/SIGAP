package com.sigap.backend.Users.Repository;

// Indica que esta interfaz es un componente de acceso a datos

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sigap.backend.Users.Entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
     // Busca un usuario por su correo electrónico
    User findByEmail(String email);

    // Comprueba si ya existe un usuario con ese correo electrónico
    boolean existsByEmail(String email);

    // Igual que la anterior, sin distinguir mayúsculas de minúsculas
    boolean existsByEmailIgnoreCase(String email);
}
