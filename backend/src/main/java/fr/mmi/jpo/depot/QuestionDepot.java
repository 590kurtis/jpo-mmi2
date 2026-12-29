package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionDepot extends JpaRepository<Question, Long> {
}
