-- Base de données de la JPO MMI (MySQL). Structure et données d'exemple, sans aucun compte.
-- Le compte admin est créé par l'application au premier démarrage.

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
DROP TABLE IF EXISTS `annonces`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `annonces` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_annonce` datetime(6) NOT NULL,
  `texte` varchar(250) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `choix`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `choix` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `libelle` varchar(150) NOT NULL,
  `question_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKmiksvvt18m41qxmvn8mcmgrar` (`question_id`),
  CONSTRAINT `FKmiksvvt18m41qxmvn8mcmgrar` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `commentaires`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `commentaires` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_commentaire` datetime(6) NOT NULL,
  `note` int(11) NOT NULL,
  `texte` varchar(500) NOT NULL,
  `evenement_id` bigint(20) NOT NULL,
  `participant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKnrnck6j058av14ih6bya2vaqh` (`evenement_id`),
  KEY `FKn6040af46lks7lr8x2k9syyoy` (`participant_id`),
  CONSTRAINT `FKn6040af46lks7lr8x2k9syyoy` FOREIGN KEY (`participant_id`) REFERENCES `participants` (`id`),
  CONSTRAINT `FKnrnck6j058av14ih6bya2vaqh` FOREIGN KEY (`evenement_id`) REFERENCES `evenements` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `evenements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `evenements` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `debut` datetime(6) NOT NULL,
  `description` varchar(1000) NOT NULL,
  `fin` datetime(6) NOT NULL,
  `lieu` varchar(120) NOT NULL,
  `places` int(11) NOT NULL,
  `titre` varchar(120) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `inscriptions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `inscriptions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `evenement_id` bigint(20) NOT NULL,
  `participant_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3wrk342ooxr7vaxg4t9ygf6i` (`participant_id`,`evenement_id`),
  KEY `FK5q97hk56trnpodnpptaomnppn` (`evenement_id`),
  CONSTRAINT `FK5q97hk56trnpodnpptaomnppn` FOREIGN KEY (`evenement_id`) REFERENCES `evenements` (`id`),
  CONSTRAINT `FKhrk4psdl0kq5jglvioje9kmjh` FOREIGN KEY (`participant_id`) REFERENCES `participants` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `participants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `participants` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `confirme` bit(1) NOT NULL DEFAULT b'0',
  `date_inscription` datetime(6) NOT NULL,
  `distance_km` int(11) NOT NULL,
  `email` varchar(150) NOT NULL,
  `nom` varchar(80) NOT NULL,
  `prenom` varchar(80) NOT NULL,
  `present` bit(1) NOT NULL,
  `transport` varchar(40) NOT NULL,
  `type_bac` varchar(40) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5twl8ou1bu7oonhaubl6qeouh` (`email`),
  UNIQUE KEY `UK7awf3xfek9a6g0ldmrp7i0gl1` (`user_id`),
  CONSTRAINT `FKghixrahoj1s8cloinfx8lyeqa` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `questions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `questions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `intitule` varchar(250) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `reponses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `reponses` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `choix_id` bigint(20) NOT NULL,
  `participant_id` bigint(20) NOT NULL,
  `question_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK7w3pyaounc48iqq8rry9axitq` (`participant_id`,`question_id`),
  KEY `FKk0xvtmu8fc6kqfjthcxo94j4a` (`choix_id`),
  KEY `FKt9mahd2wvduryn2yfrro2nxef` (`question_id`),
  CONSTRAINT `FK2ecbtodbjka597qo1hpmhcg3s` FOREIGN KEY (`participant_id`) REFERENCES `participants` (`id`),
  CONSTRAINT `FKk0xvtmu8fc6kqfjthcxo94j4a` FOREIGN KEY (`choix_id`) REFERENCES `choix` (`id`),
  CONSTRAINT `FKt9mahd2wvduryn2yfrro2nxef` FOREIGN KEY (`question_id`) REFERENCES `questions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `ressources`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ressources` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `titre` varchar(120) NOT NULL,
  `type_ressource` varchar(40) NOT NULL,
  `url` varchar(500) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `mot_de_passe` varchar(100) NOT NULL,
  `role` enum('ADMIN','VISITEUR') NOT NULL,
  `username` varchar(150) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

INSERT INTO `evenements` (`id`, `debut`, `description`, `fin`, `lieu`, `places`, `titre`) VALUES (1,'2027-01-30 10:00:00.000000','Le BUT MMI en trois ans : parcours, projets et débouchés.','2027-01-30 10:45:00.000000','Amphithéâtre',120,'Présentation de la formation'),
(2,'2027-01-30 11:00:00.000000','Créez votre première page avec des étudiants.','2027-01-30 12:00:00.000000','Salle informatique',20,'Atelier développement web'),
(3,'2027-01-30 11:30:00.000000','Plateau, régie et montage.','2027-01-30 12:00:00.000000','Studio',15,'Visite du studio audiovisuel'),
(4,'2027-01-30 14:00:00.000000','De l\'idée à l\'affiche, en une heure.','2027-01-30 15:00:00.000000','Salle de création',20,'Atelier création graphique'),
(5,'2027-01-30 15:30:00.000000','Posez toutes vos questions sur la vie en MMI.','2027-01-30 16:30:00.000000','Hall',50,'Rencontre avec les étudiants');

INSERT INTO `ressources` (`id`, `titre`, `type_ressource`, `url`) VALUES (1,'Brochure du BUT MMI (PDF)','Brochure','https://iut.univ-gustave-eiffel.fr/fileadmin/redaction/IUT/BUT_MMI.pdf'),
(2,'Une journée à l\'université en caméra embarquée','Vidéo','https://www.youtube.com/watch?v=FvcgVFvmEko'),
(3,'La JPO sur le site de l\'université','Autre','https://www.univ-gustave-eiffel.fr/la-formation/jpo');

INSERT INTO `questions` (`id`, `intitule`) VALUES (1,'Comment avez-vous connu la JPO ?'),
(2,'La visite vous a-t-elle été utile ?'),
(3,'Envisagez-vous de candidater en MMI ?');

INSERT INTO `choix` (`id`, `libelle`, `question_id`) VALUES (1,'Parcoursup',1),
(2,'Lycée ou salon',1),
(3,'Réseaux sociaux',1),
(4,'Bouche-à-oreille',1),
(5,'Très utile',2),
(6,'Plutôt utile',2),
(7,'Peu utile',2),
(8,'Inutile',2),
(9,'Oui',3),
(10,'Peut-être',3),
(11,'Non',3),
(12,'Je suis accompagnateur',3);
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

