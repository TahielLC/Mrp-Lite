package unpsjb.labprog.backend.business;

import org.springframework.data.jpa.repository.JpaRepository;

import unpsjb.labprog.backend.model.Planificacion;

public interface PlanificacionRepository extends JpaRepository<Planificacion, Integer> {

}
