
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.ClienteEntity;
import com.nathalia.ProjPizzariaWeb2.data.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas aos clientes da pizzaria.
 * <p>
 * Realiza a listagem, o cadastro, a atualização e a exclusão de clientes,
 * além de validar os dados obrigatórios antes de salvar os registros.
 *
 * @author Nathalia
 */
@Service
public class ClienteService {

    /** Repositório responsável pelas operações de acesso aos dados dos clientes. */
    private final ClienteRepository repository;

    /**
     * Inicializa o serviço com o repositório de clientes.
     *
     * @param repository repositório utilizado para consultar e persistir clientes
     */
    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    /**
     * Lista todos os clientes cadastrados no sistema.
     *
     * @return lista contendo os clientes encontrados;
     *         retorna uma lista vazia caso não existam registros
     */
    public List<ClienteEntity> listar() {
        return repository.findAll();
    }

    /**
     * Cadastra um novo cliente após validar os dados obrigatórios.
     * <p>
     * Define o identificador como nulo para garantir que o registro
     * seja tratado como uma nova inserção pelo repositório.
     *
     * @param cliente dados do cliente que será cadastrado
     * @return entidade do cliente após a persistência
     * @throws IllegalArgumentException se algum dado obrigatório estiver vazio
     */
    public ClienteEntity cadastrar(ClienteEntity cliente) {
        validar(cliente);
        cliente.setId(null);
        return repository.save(cliente);
    }

    /**
     * Atualiza os dados de um cliente já cadastrado.
     * <p>
     * Primeiro valida os dados recebidos e localiza o cliente pelo
     * identificador informado. Em seguida, preserva a data de criação
     * do registro original antes de salvar as alterações.
     *
     * @param id identificador do cliente que será atualizado
     * @param cliente novos dados do cliente
     * @return entidade do cliente após a atualização
     * @throws IllegalArgumentException se algum dado obrigatório estiver vazio
     *         ou se o cliente não for encontrado
     */
    public ClienteEntity atualizar(Integer id, ClienteEntity cliente) {
        validar(cliente);

        ClienteEntity atual = repository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Cliente não encontrado."));

        cliente.setId(id);
        cliente.setCriadoEm(atual.getCriadoEm());
        return repository.save(cliente);
    }

    /**
     * Exclui um cliente utilizando seu identificador.
     *
     * @param id identificador do cliente que será excluído
     */
    public void excluir(Integer id) {
        repository.deleteById(id);
    }

    /**
     * Valida os campos obrigatórios da entidade do cliente.
     * <p>
     * Verifica se nome, CPF e telefone foram informados.
     *
     * @param cliente entidade do cliente que será validada
     * @throws IllegalArgumentException se o nome, CPF ou telefone
     *         estiver nulo ou em branco
     */
    private void validar(ClienteEntity cliente) {
        if (vazio(cliente.getNome())) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (vazio(cliente.getCpf())) {
            throw new IllegalArgumentException("O CPF é obrigatório.");
        }
        if (vazio(cliente.getTelefone())) {
            throw new IllegalArgumentException("O telefone é obrigatório.");
        }
    }

    /**
     * Verifica se um texto está vazio, contém apenas espaços em branco
     * ou possui valor nulo.
     *
     * @param texto conteúdo que será verificado
     * @return {@code true} se o texto for nulo ou estiver em branco;
     *         {@code false} caso contrário
     */
    private boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}