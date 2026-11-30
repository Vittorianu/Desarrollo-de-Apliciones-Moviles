package cl.tratohecho.backend;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistroComercialRepository extends JpaRepository<RegistroComercial, String> {
    List<RegistroComercial> findAllByTipoRecursoOrderById(String tipoRecurso);

    Optional<RegistroComercial> findByIdAndTipoRecurso(String id, String tipoRecurso);
}