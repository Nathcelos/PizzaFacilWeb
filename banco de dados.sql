-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: pizza_facil
-- ------------------------------------------------------
-- Server version	8.0.45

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
-- Table structure for table `caixa_movimentacoes`
--

DROP TABLE IF EXISTS `caixa_movimentacoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `caixa_movimentacoes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `sessao_id` int NOT NULL,
  `pedido_id` int DEFAULT NULL,
  `funcionario_id` int DEFAULT NULL,
  `data_movimentacao` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `descricao` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `forma_pagamento` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `valor` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `pedido_id` (`pedido_id`),
  KEY `fk_mov_caixa_sessao` (`sessao_id`),
  KEY `fk_mov_caixa_funcionario` (`funcionario_id`),
  KEY `idx_mov_caixa_data` (`data_movimentacao`),
  CONSTRAINT `fk_mov_caixa_funcionario` FOREIGN KEY (`funcionario_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `fk_mov_caixa_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`),
  CONSTRAINT `fk_mov_caixa_sessao` FOREIGN KEY (`sessao_id`) REFERENCES `caixa_sessoes` (`id`),
  CONSTRAINT `chk_mov_caixa_valor` CHECK ((`valor` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `caixa_movimentacoes`
--

LOCK TABLES `caixa_movimentacoes` WRITE;
/*!40000 ALTER TABLE `caixa_movimentacoes` DISABLE KEYS */;
INSERT INTO `caixa_movimentacoes` VALUES (1,1,NULL,NULL,'2026-12-15 04:06:39','pedido 5','entrada','Dinheiro',300.00),(2,1,NULL,NULL,'2026-12-15 04:06:58','troco pedido 5','saida','Dinheiro',30.00),(3,2,NULL,NULL,'2026-12-24 11:31:27','pedido 5','entrada','PIX',300.00),(4,2,2,NULL,'2026-12-26 00:13:09','Venda do pedido #2','entrada','Cartão de crédito',80.00);
/*!40000 ALTER TABLE `caixa_movimentacoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `caixa_sessoes`
--

DROP TABLE IF EXISTS `caixa_sessoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `caixa_sessoes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `funcionario_id` int DEFAULT NULL,
  `responsavel` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `valor_inicial` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total_entradas` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total_saidas` decimal(10,2) NOT NULL DEFAULT '0.00',
  `saldo_final` decimal(10,2) DEFAULT NULL,
  `aberto_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fechado_em` datetime DEFAULT NULL,
  `status` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_caixa_funcionario` (`funcionario_id`),
  KEY `idx_caixa_status` (`status`),
  KEY `idx_caixa_abertura` (`aberto_em`),
  CONSTRAINT `fk_caixa_funcionario` FOREIGN KEY (`funcionario_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `chk_caixa_valor_inicial` CHECK ((`valor_inicial` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `caixa_sessoes`
--

LOCK TABLES `caixa_sessoes` WRITE;
/*!40000 ALTER TABLE `caixa_sessoes` DISABLE KEYS */;
INSERT INTO `caixa_sessoes` VALUES (1,NULL,'Maria',200.00,300.00,30.00,470.00,'2026-12-15 04:06:23','2026-12-15 07:07:10','fechado'),(2,NULL,'Maria',100.00,0.00,0.00,NULL,'2026-12-24 11:31:14',NULL,'aberto');
/*!40000 ALTER TABLE `caixa_sessoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cargos`
--

DROP TABLE IF EXISTS `cargos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cargos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `nome` (`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cargos`
--

LOCK TABLES `cargos` WRITE;
/*!40000 ALTER TABLE `cargos` DISABLE KEYS */;
INSERT INTO `cargos` VALUES (2,'atendente'),(5,'Atendente de Teste'),(3,'cozinheiro'),(4,'entregador'),(1,'gerente');
/*!40000 ALTER TABLE `cargos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cpf` varchar(14) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cep` varchar(9) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `rua` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `numero` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bairro` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `complemento` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `criado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `atualizado_em` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `cpf` (`cpf`),
  KEY `idx_clientes_nome` (`nome`),
  KEY `idx_clientes_telefone` (`telefone`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (2,'Cliente Teste','12345678901','51999999999','teste@exemplo.com','90000000','Rua de Teste','100','Centro','','2026-12-15 01:58:24','2026-12-15 01:58:24'),(3,'Maria de Lurdes','111.444.777-35','51 98121233','maria@gmail.com','00000000','Rua das Flores','123','Margaridas','Casa rosa','2026-12-23 23:27:06','2026-12-23 23:27:06');
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estoque_itens`
--

DROP TABLE IF EXISTS `estoque_itens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estoque_itens` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `categoria` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantidade` decimal(10,2) NOT NULL DEFAULT '0.00',
  `unidade` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `estoque_minimo` decimal(10,2) NOT NULL DEFAULT '0.00',
  `fornecedor` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `validade` date DEFAULT NULL,
  `criado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `atualizado_em` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_estoque_nome` (`nome`),
  KEY `idx_estoque_validade` (`validade`),
  CONSTRAINT `chk_estoque_minimo` CHECK ((`estoque_minimo` >= 0)),
  CONSTRAINT `chk_estoque_quantidade` CHECK ((`quantidade` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estoque_itens`
--

LOCK TABLES `estoque_itens` WRITE;
/*!40000 ALTER TABLE `estoque_itens` DISABLE KEYS */;
INSERT INTO `estoque_itens` VALUES (1,'Farinha','ingredientes',5.00,'kg',20.00,'','2027-09-20','2026-12-15 04:03:23','2026-12-24 00:19:34'),(2,'Caixa','embalagens',100.00,'unidade',40.00,'Embalagens boas',NULL,'2026-12-24 00:20:02','2026-12-24 00:20:02'),(3,'Queijo','ingredientes',12.00,'kg',40.00,'Especial Queijos','2000-12-20','2026-12-26 00:50:02','2026-12-26 00:50:02');
/*!40000 ALTER TABLE `estoque_itens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `estoque_movimentacoes`
--

DROP TABLE IF EXISTS `estoque_movimentacoes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `estoque_movimentacoes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `estoque_item_id` int NOT NULL,
  `funcionario_id` int DEFAULT NULL,
  `tipo` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantidade` decimal(10,2) NOT NULL,
  `descricao` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `movimentado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_mov_estoque_item` (`estoque_item_id`),
  KEY `fk_mov_estoque_funcionario` (`funcionario_id`),
  CONSTRAINT `fk_mov_estoque_funcionario` FOREIGN KEY (`funcionario_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `fk_mov_estoque_item` FOREIGN KEY (`estoque_item_id`) REFERENCES `estoque_itens` (`id`),
  CONSTRAINT `chk_mov_estoque_quantidade` CHECK ((`quantidade` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `estoque_movimentacoes`
--

LOCK TABLES `estoque_movimentacoes` WRITE;
/*!40000 ALTER TABLE `estoque_movimentacoes` DISABLE KEYS */;
INSERT INTO `estoque_movimentacoes` VALUES (1,1,NULL,'ajuste',11.00,'Ajuste de quantidade no estoque','2026-12-15 04:03:58'),(2,1,NULL,'ajuste',5.00,'','2026-12-24 00:19:34');
/*!40000 ALTER TABLE `estoque_movimentacoes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `funcionarios`
--

DROP TABLE IF EXISTS `funcionarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `funcionarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `usuario_id` int NOT NULL,
  `cargo_id` int NOT NULL,
  `nome` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cpf` varchar(14) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `criado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `usuario_id` (`usuario_id`),
  UNIQUE KEY `cpf` (`cpf`),
  KEY `fk_funcionario_cargo` (`cargo_id`),
  CONSTRAINT `fk_funcionario_cargo` FOREIGN KEY (`cargo_id`) REFERENCES `cargos` (`id`),
  CONSTRAINT `fk_funcionario_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `funcionarios`
--

LOCK TABLES `funcionarios` WRITE;
/*!40000 ALTER TABLE `funcionarios` DISABLE KEYS */;
INSERT INTO `funcionarios` VALUES (4,3,1,'Gerente','11111111111','51999990001','gerente@pizzafacil.com','ativo','2026-12-15 03:27:11'),(5,4,2,'Atendente','22222222222','51999990002','atendente@pizzafacil.com','ativo','2026-12-15 03:27:11'),(6,5,3,'Cozinheiro','33333333333','51999990003','cozinheiro@pizzafacil.com','ativo','2026-12-15 03:27:11'),(7,6,4,'Entregador','44444444444','51999990004','entregador@pizzafacil.com','ativo','2026-12-15 03:27:11'),(8,7,5,'Funcionário Teste','111111111-11','51 2222-2222','teste@gmail.com','inativo','2026-12-15 04:05:55'),(9,8,2,'Funcionário Teste 2','111111111-12','51 2222-2223','teste2@gmail.com','inativo','2026-12-24 00:32:49');
/*!40000 ALTER TABLE `funcionarios` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_entregas`
--

DROP TABLE IF EXISTS `pedido_entregas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_entregas` (
  `id` int NOT NULL AUTO_INCREMENT,
  `pedido_id` int NOT NULL,
  `tipo` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `endereco` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `numero` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `bairro` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `complemento` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `entregador_id` int DEFAULT NULL,
  `status_entrega` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `pedido_id` (`pedido_id`),
  KEY `fk_entrega_entregador` (`entregador_id`),
  CONSTRAINT `fk_entrega_entregador` FOREIGN KEY (`entregador_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `fk_entrega_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_entregas`
--

LOCK TABLES `pedido_entregas` WRITE;
/*!40000 ALTER TABLE `pedido_entregas` DISABLE KEYS */;
INSERT INTO `pedido_entregas` VALUES (1,1,'Delivery','rua flores','123','jardins','casa rosa',NULL,NULL),(2,2,'Delivery','rua flores','123','jardins','casa rosa',NULL,NULL),(3,3,'Delivery','rua flores','123','jardins','casa rosa',NULL,NULL);
/*!40000 ALTER TABLE `pedido_entregas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_itens`
--

DROP TABLE IF EXISTS `pedido_itens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_itens` (
  `id` int NOT NULL AUTO_INCREMENT,
  `pedido_id` int NOT NULL,
  `produto_id` int NOT NULL,
  `segundo_sabor_id` int DEFAULT NULL,
  `tamanho` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descricao_item` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantidade` int NOT NULL,
  `preco_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_item_produto` (`produto_id`),
  KEY `fk_item_segundo_sabor` (`segundo_sabor_id`),
  KEY `idx_pedido_itens_pedido` (`pedido_id`),
  CONSTRAINT `fk_item_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_item_produto` FOREIGN KEY (`produto_id`) REFERENCES `produtos` (`id`),
  CONSTRAINT `fk_item_segundo_sabor` FOREIGN KEY (`segundo_sabor_id`) REFERENCES `produtos` (`id`),
  CONSTRAINT `chk_item_quantidade` CHECK ((`quantidade` > 0)),
  CONSTRAINT `chk_item_valores` CHECK (((`preco_unitario` >= 0) and (`subtotal` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_itens`
--

LOCK TABLES `pedido_itens` WRITE;
/*!40000 ALTER TABLE `pedido_itens` DISABLE KEYS */;
INSERT INTO `pedido_itens` VALUES (1,1,2,NULL,'media','Pizza media: Mussarela',1,45.00,45.00),(2,1,14,NULL,'unico','Sprite',1,10.00,10.00),(3,1,10,NULL,'unico','Borda recheada',1,8.00,8.00),(4,2,2,NULL,'grande','Pizza grande: Mussarela',1,55.00,55.00),(5,2,14,NULL,'unico','Sprite',1,10.00,10.00),(6,2,10,NULL,'unico','Borda recheada',1,8.00,8.00),(7,3,1,NULL,'grande','Pizza grande: Calabresa',1,55.00,55.00),(8,3,7,NULL,'unico','Guaraná 2L',1,10.00,10.00),(9,3,10,NULL,'unico','Borda recheada',1,8.00,8.00),(10,3,11,NULL,'unico','Queijo extra',1,6.00,6.00),(11,3,12,NULL,'unico','Bacon',1,7.00,7.00);
/*!40000 ALTER TABLE `pedido_itens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_pagamentos`
--

DROP TABLE IF EXISTS `pedido_pagamentos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_pagamentos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `pedido_id` int NOT NULL,
  `forma_pagamento` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `valor` decimal(10,2) NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `pago_em` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `pedido_id` (`pedido_id`),
  CONSTRAINT `fk_pagamento_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_pagamento_valor` CHECK ((`valor` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_pagamentos`
--

LOCK TABLES `pedido_pagamentos` WRITE;
/*!40000 ALTER TABLE `pedido_pagamentos` DISABLE KEYS */;
INSERT INTO `pedido_pagamentos` VALUES (1,1,'Cartão de crédito',70.00,'pendente',NULL),(2,2,'Cartão de crédito',80.00,'pago','2026-12-26 00:12:08'),(3,3,'PIX',93.00,'pendente',NULL);
/*!40000 ALTER TABLE `pedido_pagamentos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido_status_historico`
--

DROP TABLE IF EXISTS `pedido_status_historico`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido_status_historico` (
  `id` int NOT NULL AUTO_INCREMENT,
  `pedido_id` int NOT NULL,
  `funcionario_id` int DEFAULT NULL,
  `status_anterior` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status_novo` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `alterado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_historico_pedido` (`pedido_id`),
  KEY `fk_historico_funcionario` (`funcionario_id`),
  CONSTRAINT `fk_historico_funcionario` FOREIGN KEY (`funcionario_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `fk_historico_pedido` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido_status_historico`
--

LOCK TABLES `pedido_status_historico` WRITE;
/*!40000 ALTER TABLE `pedido_status_historico` DISABLE KEYS */;
INSERT INTO `pedido_status_historico` VALUES (1,3,4,'Aguardando confirmação','Em preparo','2026-12-24 11:09:59'),(2,2,4,'Aguardando confirmação','Pronto','2026-12-24 11:10:07'),(3,1,4,'Aguardando confirmação','Saiu para entrega','2026-12-24 11:10:13'),(4,2,4,'Pronto','Saiu para entrega','2026-12-26 00:12:03'),(5,2,4,'Saiu para entrega','Concluído','2026-12-26 00:12:08');
/*!40000 ALTER TABLE `pedido_status_historico` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedidos`
--

DROP TABLE IF EXISTS `pedidos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedidos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `cliente_id` int NOT NULL,
  `funcionario_id` int NOT NULL,
  `data_pedido` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Aguardando confirmação',
  `subtotal` decimal(10,2) NOT NULL DEFAULT '0.00',
  `taxa_entrega` decimal(10,2) NOT NULL DEFAULT '0.00',
  `total` decimal(10,2) NOT NULL DEFAULT '0.00',
  `observacoes` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_pedido_funcionario` (`funcionario_id`),
  KEY `idx_pedidos_data` (`data_pedido`),
  KEY `idx_pedidos_status` (`status`),
  KEY `idx_pedidos_cliente` (`cliente_id`),
  CONSTRAINT `fk_pedido_cliente` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `fk_pedido_funcionario` FOREIGN KEY (`funcionario_id`) REFERENCES `funcionarios` (`id`),
  CONSTRAINT `chk_pedido_valores` CHECK (((`subtotal` >= 0) and (`taxa_entrega` >= 0) and (`total` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedidos`
--

LOCK TABLES `pedidos` WRITE;
/*!40000 ALTER TABLE `pedidos` DISABLE KEYS */;
INSERT INTO `pedidos` VALUES (1,3,4,'2026-12-24 00:43:13','Saiu para entrega',63.00,7.00,70.00,''),(2,3,4,'2026-12-24 01:29:54','Concluído',73.00,7.00,80.00,''),(3,3,4,'2026-12-24 11:09:38','Em preparo',86.00,7.00,93.00,'');
/*!40000 ALTER TABLE `pedidos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `produto_precos`
--

DROP TABLE IF EXISTS `produto_precos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `produto_precos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `produto_id` int NOT NULL,
  `tamanho` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `preco` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_produto_tamanho` (`produto_id`,`tamanho`),
  UNIQUE KEY `UKfjm1sta9a0h32mlr40ifqek8v` (`produto_id`,`tamanho`),
  CONSTRAINT `fk_preco_produto` FOREIGN KEY (`produto_id`) REFERENCES `produtos` (`id`),
  CONSTRAINT `chk_preco_positivo` CHECK ((`preco` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `produto_precos`
--

LOCK TABLES `produto_precos` WRITE;
/*!40000 ALTER TABLE `produto_precos` DISABLE KEYS */;
INSERT INTO `produto_precos` VALUES (1,1,'pequena',35.00),(2,4,'pequena',35.00),(3,2,'pequena',35.00),(5,5,'pequena',35.00),(8,1,'media',45.00),(9,4,'media',45.00),(10,2,'media',45.00),(12,5,'media',45.00),(15,1,'grande',55.00),(16,4,'grande',55.00),(17,2,'grande',55.00),(19,5,'grande',55.00),(22,8,'unico',4.00),(23,6,'unico',12.00),(24,7,'unico',10.00),(25,9,'unico',8.00),(26,12,'unico',7.00),(27,10,'unico',8.00),(28,11,'unico',6.00),(29,14,'unico',10.00),(30,15,'pequena',35.00),(31,15,'media',45.00),(32,15,'grande',55.00);
/*!40000 ALTER TABLE `produto_precos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `produtos`
--

DROP TABLE IF EXISTS `produtos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `produtos` (
  `id` int NOT NULL AUTO_INCREMENT,
  `nome` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `categoria` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `descricao` text COLLATE utf8mb4_unicode_ci,
  `disponibilidade` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `criado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `atualizado_em` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_produto_categoria_nome` (`categoria`,`nome`),
  UNIQUE KEY `UKojag22yge5sqdbmc6jid9ejn8` (`categoria`,`nome`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `produtos`
--

LOCK TABLES `produtos` WRITE;
/*!40000 ALTER TABLE `produtos` DISABLE KEYS */;
INSERT INTO `produtos` VALUES (1,'Calabresa','pizza','Pizza de calabresa','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(2,'Mussarela','pizza','Pizza de mussarela','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(4,'Frango com Catupiry','pizza','Pizza de frango com catupiry','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(5,'Quatro Queijos','pizza','Pizza quatro queijos','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(6,'Coca-Cola 2L','bebida','Refrigerante 2 litros','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(7,'Guaraná 2L','bebida','Refrigerante 2 litros','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(8,'Água','bebida','Água','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(9,'Suco','bebida','Suco','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(10,'Borda recheada','adicional','Adicional de borda recheada','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(11,'Queijo extra','adicional','Adicional de queijo','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(12,'Bacon','adicional','Adicional de bacon','disponivel','2026-12-14 23:09:19','2026-12-14 23:09:19'),(14,'Sprite','bebida','Refrigerante 2L de limão','disponivel','2026-12-15 03:55:46','2026-12-24 00:14:25'),(15,'Marguerita','pizza','Queijo, tomate e folhas de manjericão','disponivel','2026-12-24 00:14:07','2026-12-24 00:14:07');
/*!40000 ALTER TABLE `produtos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `id` int NOT NULL AUTO_INCREMENT,
  `login` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `senha_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ativo` tinyint(1) NOT NULL DEFAULT '1',
  `criado_em` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `login` (`login`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuarios`
--

LOCK TABLES `usuarios` WRITE;
/*!40000 ALTER TABLE `usuarios` DISABLE KEYS */;
INSERT INTO `usuarios` VALUES (1,'funcionario.teste','123456',1,'2026-12-15 02:20:46'),(3,'gerente','pbkdf2:z8X/3a8D2G0YSQARc5uWeg==:Ye11ohO9afufHcJebxMkw0frapAHGxawrkiWKGPutq8=',1,'2026-12-15 03:27:11'),(4,'atendente','pbkdf2:yjky20Nih8MGTOhiMt03cw==:Hky33hF3eA9bfb/2508zfBN9VSuy2fS6ZjviYITs/3k=',1,'2026-12-15 03:27:11'),(5,'cozinheiro','pbkdf2:pIQAR61FIhKX+S70GgI4Ng==:G1HcAO/9DgnxT9ylIF+j9jXC+aumJaQoBLLAE0UYQI0=',1,'2026-12-15 03:27:11'),(6,'entregador','pbkdf2:oT36Yzju61xgC6/YOfq87A==:YxiHoywEhKhosUq7aO4Aix+fsawD2ip+pAgjIQ5rEzk=',1,'2026-12-15 03:27:11'),(7,'teste','123456',0,'2026-12-15 04:05:55'),(8,'teste2','pbkdf2:GEdQUOZ/pREtvaXdLcYKbw==:H8C/PtT8WzmIBWNgfNb+hr084qERa2Xf4IbUUUcINnU=',0,'2026-12-24 00:32:49');
/*!40000 ALTER TABLE `usuarios` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-26  1:41:59
