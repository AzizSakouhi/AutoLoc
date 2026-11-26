package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Règle : on additionne le montant total des contrats valides,
    // rattachés à l'agence du véhicule de la réservation.
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO(a.idAgence, a.nom, SUM(c.montantTotal))
            FROM Contrat c JOIN c.reservation r JOIN r.vehicule v JOIN v.agence a
            WHERE c.valide = true
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    @Query("""
            SELECT c FROM Contrat c
            WHERE c.dateEcheance BETWEEN :aujourdhui AND :dateLimite
            ORDER BY c.dateEcheance
            """)
    List<Contrat> trouverContratsAEcheanceProche(@Param("aujourdhui") LocalDate aujourdhui,
                                                 @Param("dateLimite") LocalDate dateLimite);
}