-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: sistemadellamadas
-- ------------------------------------------------------
-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `atencion`
--

DROP TABLE IF EXISTS `atencion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `atencion` (
  `AtencionID` int NOT NULL AUTO_INCREMENT,
  `FechaHora` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `DescripcionProblema` text NOT NULL,
  `SolucionBrindada` text,
  `Estado` varchar(50) NOT NULL,
  `ClienteID_FK` int DEFAULT NULL,
  `TipoServicioID_FK` int DEFAULT NULL,
  `EmpleadoID_FK` int DEFAULT NULL,
  PRIMARY KEY (`AtencionID`),
  KEY `ClienteID_FK` (`ClienteID_FK`),
  KEY `TipoServicioID_FK` (`TipoServicioID_FK`),
  KEY `EmpleadoID_FK` (`EmpleadoID_FK`),
  CONSTRAINT `atencion_ibfk_1` FOREIGN KEY (`ClienteID_FK`) REFERENCES `cliente` (`ClienteID`),
  CONSTRAINT `atencion_ibfk_2` FOREIGN KEY (`TipoServicioID_FK`) REFERENCES `tiposervicio` (`TipoServicioID`),
  CONSTRAINT `atencion_ibfk_4` FOREIGN KEY (`EmpleadoID_FK`) REFERENCES `empleado` (`EmpleadoID`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `atencion`
--

LOCK TABLES `atencion` WRITE;
/*!40000 ALTER TABLE `atencion` DISABLE KEYS */;
INSERT INTO `atencion` VALUES (1,'2025-11-21 14:27:25','Consulta de servicio con problema de telefonia','esperar a que el sistema responda','Abierto',1,1,1),(2,'2025-11-21 14:52:52','No se efectuo el pago','Se realizo un pago posterior que si se registro','Cerrado',1,2,1),(3,'2025-11-21 16:45:49','Pago procesado pero cobro mas','se devolvio el dinero sobrante','En Proceso',1,2,1);
/*!40000 ALTER TABLE `atencion` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cargo`
--

DROP TABLE IF EXISTS `cargo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cargo` (
  `CargoID` int NOT NULL AUTO_INCREMENT,
  `NombreCargo` varchar(100) NOT NULL,
  PRIMARY KEY (`CargoID`),
  UNIQUE KEY `NombreCargo` (`NombreCargo`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cargo`
--

LOCK TABLES `cargo` WRITE;
/*!40000 ALTER TABLE `cargo` DISABLE KEYS */;
INSERT INTO `cargo` VALUES (5,'Administrador de Sistema'),(1,'Operador de Call Center'),(2,'Soporte Técnico Nivel 1'),(3,'Soporte Técnico Nivel 2'),(4,'Supervisor de Área');
/*!40000 ALTER TABLE `cargo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cargopermiso`
--

DROP TABLE IF EXISTS `cargopermiso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cargopermiso` (
  `CargoID_FK` int NOT NULL,
  `PermisoID_FK` int NOT NULL,
  PRIMARY KEY (`CargoID_FK`,`PermisoID_FK`),
  KEY `PermisoID_FK` (`PermisoID_FK`),
  CONSTRAINT `cargopermiso_ibfk_1` FOREIGN KEY (`CargoID_FK`) REFERENCES `cargo` (`CargoID`),
  CONSTRAINT `cargopermiso_ibfk_2` FOREIGN KEY (`PermisoID_FK`) REFERENCES `permiso` (`PermisoID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cargopermiso`
--

LOCK TABLES `cargopermiso` WRITE;
/*!40000 ALTER TABLE `cargopermiso` DISABLE KEYS */;
/*!40000 ALTER TABLE `cargopermiso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cliente`
--

DROP TABLE IF EXISTS `cliente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente` (
  `ClienteID` int NOT NULL AUTO_INCREMENT,
  `NombreCompleto` varchar(150) NOT NULL,
  `Telefono` varchar(20) DEFAULT NULL,
  `Direccion` varchar(255) DEFAULT NULL,
  `DUI` varchar(15) DEFAULT NULL,
  `Email` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`ClienteID`),
  UNIQUE KEY `DUI` (`DUI`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente`
--

LOCK TABLES `cliente` WRITE;
/*!40000 ALTER TABLE `cliente` DISABLE KEYS */;
INSERT INTO `cliente` VALUES (1,'Boris Oviedo','77777777','Nahulingo','0123','obo@gmail.com'),(4,'Izuna','12345678','Nahulingo','01234','nose@gmail.com'),(5,'Juan Perez','11221133','Juayua','01221144','juan@perez.com'),(6,'Isaac Perez','12344321','Tamanique','33443344','isaac@gmail.com'),(7,'Carlos Empiero','44559911','Nahulingo','66767676','carlos@gmail.com'),(8,'Lesslie Escobar','7012-1212','Sonsonate Sonsonate','12349012-3','less@gmail.com');
/*!40000 ALTER TABLE `cliente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `empleado`
--

DROP TABLE IF EXISTS `empleado`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `empleado` (
  `EmpleadoID` int NOT NULL AUTO_INCREMENT,
  `Nombres` varchar(100) NOT NULL,
  `Apellidos` varchar(100) NOT NULL,
  `DUI` varchar(15) DEFAULT NULL,
  `Direccion` varchar(255) DEFAULT NULL,
  `Telefono` varchar(20) DEFAULT NULL,
  `CargoID_FK` int DEFAULT NULL,
  PRIMARY KEY (`EmpleadoID`),
  UNIQUE KEY `DUI` (`DUI`),
  KEY `CargoID_FK` (`CargoID_FK`),
  CONSTRAINT `empleado_ibfk_1` FOREIGN KEY (`CargoID_FK`) REFERENCES `cargo` (`CargoID`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `empleado`
--

LOCK TABLES `empleado` WRITE;
/*!40000 ALTER TABLE `empleado` DISABLE KEYS */;
INSERT INTO `empleado` VALUES (1,'Administrador','General','00000000-0',NULL,'0000-0000',5),(2,'Fausto Alarcon','','0112','','12341234',1),(3,'Carlos Ocelote','','11221122','','12341234',2),(4,'Jesus','Zacapa','12398712','San Salvador','55115511',1),(5,'Enrique','Ocelote','66556655','Juayua','22331122',1),(6,'Ignacio Roberto','Juarez Saldaña','12345612','Juayua','12341212',1),(7,'Alejandro','Guzman','01223456-7','Nahulingo','1234-1234',1);
/*!40000 ALTER TABLE `empleado` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permiso`
--

DROP TABLE IF EXISTS `permiso`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permiso` (
  `PermisoID` int NOT NULL AUTO_INCREMENT,
  `NombrePermiso` varchar(100) NOT NULL,
  PRIMARY KEY (`PermisoID`),
  UNIQUE KEY `NombrePermiso` (`NombrePermiso`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permiso`
--

LOCK TABLES `permiso` WRITE;
/*!40000 ALTER TABLE `permiso` DISABLE KEYS */;
INSERT INTO `permiso` VALUES (4,'ADMINISTRAR_CLIENTES'),(1,'CREAR_EMPLEADO'),(5,'REGISTRAR_ATENCION'),(2,'VER_REPORTES_BASICOS'),(3,'VER_REPORTES_FINANCIEROS');
/*!40000 ALTER TABLE `permiso` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tiposervicio`
--

DROP TABLE IF EXISTS `tiposervicio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tiposervicio` (
  `TipoServicioID` int NOT NULL AUTO_INCREMENT,
  `NombreServicio` varchar(100) NOT NULL,
  `Descripcion` text,
  PRIMARY KEY (`TipoServicioID`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tiposervicio`
--

LOCK TABLES `tiposervicio` WRITE;
/*!40000 ALTER TABLE `tiposervicio` DISABLE KEYS */;
INSERT INTO `tiposervicio` VALUES (1,'Soporte Técnico General','Ayuda con problemas básicos de hardware o software.'),(2,'Consulta de Facturación','Dudas sobre cobros, facturas o planes de pago.'),(3,'Ventas y Promociones','Información sobre nuevos productos o upgrades.'),(4,'Reclamos y Quejas','Gestión de inconformidades del cliente.'),(5,'Solicitud de Baja','Proceso para cancelar servicios o suscripciones.'),(6,'Soporte Especializado','Asistencia técnica avanzada o de segundo nivel.'),(7,'Actualización de Datos','Cambio de dirección, teléfono o titularidad.');
/*!40000 ALTER TABLE `tiposervicio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `UsuarioID` int NOT NULL AUTO_INCREMENT,
  `NombreUsuario` varchar(50) NOT NULL,
  `Contrasena` varchar(255) NOT NULL,
  `Rol` varchar(30) NOT NULL,
  `EmpleadoID_FK` int DEFAULT NULL,
  PRIMARY KEY (`UsuarioID`),
  UNIQUE KEY `NombreUsuario` (`NombreUsuario`),
  UNIQUE KEY `EmpleadoID_FK` (`EmpleadoID_FK`),
  CONSTRAINT `usuario_ibfk_1` FOREIGN KEY (`EmpleadoID_FK`) REFERENCES `empleado` (`EmpleadoID`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (3,'admin','1234','Administrador de Sistema',1),(4,'Fausto','123456','Operador de Call Center',2),(5,'Carlos','123456','Soporte Técnico Nivel 1',3),(6,'Jesus','123456','Operador de Call Center',4),(7,'Enrique','123456','Operador de Call Center',5),(8,'Ignacio','123456','Operador de Call Center',6),(9,'Ale','123456','Operador de Call Center',7);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-11-24  9:50:48
