
package com.nathalia.ProjPizzariaWeb2.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório responsável pelo acesso e gerenciamento dos dados
 * dos clientes cadastrados no sistema da pizzaria.
 * <p>
 * Estende {@link JpaRepository}, disponibilizando operações de
 * persistência, consulta, atualização e exclusão de clientes,
 * utilizando o identificador do tipo Integer.
 * </p>
 *
 * A anotação {@link Repository} indica que a interface faz parte
 * da camada de persistência da aplicação.
 *
 * @author Nathalia
 */
@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, Integer> {

}