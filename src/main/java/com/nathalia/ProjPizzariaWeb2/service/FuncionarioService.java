
package com.nathalia.ProjPizzariaWeb2.service;

import com.nathalia.ProjPizzariaWeb2.data.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço responsável por gerenciar as operações e regras de negócio
 * relacionadas aos funcionários da pizzaria.
 * <p>
 * Realiza o cadastro, a atualização, a listagem e a alteração de status
 * dos funcionários. Também gerencia os usuários vinculados aos funcionários,
 * incluindo login, senha e situação de acesso, além da associação com cargos.
 *
 * @author Nathalia
 */
@Service
public class FuncionarioService {

    /** Repositório responsável pelas operações dos funcionários. */
    private final FuncionarioRepository funcionarios;

    /** Repositório responsável pelas operações dos usuários do sistema. */
    private final UsuarioRepository usuarios;

    /** Repositório responsável pelas consultas dos cargos. */
    private final CargoRepository cargos;

    /**
     * Inicializa o serviço com os repositórios necessários para gerenciar
     * funcionários, usuários e cargos.
     *
     * @param funcionarios repositório de funcionários
     * @param usuarios repositório de usuários
     * @param cargos repositório de cargos
     */
    public FuncionarioService(FuncionarioRepository funcionarios,
            UsuarioRepository usuarios, CargoRepository cargos) {
        this.funcionarios = funcionarios;
        this.usuarios = usuarios;
        this.cargos = cargos;
    }

    /**
     * Representa os dados de um funcionário utilizados nas operações
     * e na apresentação das informações do sistema.
     *
     * @param codigo identificador do funcionário
     * @param nome nome completo do funcionário
     * @param cpf CPF do funcionário
     * @param telefone telefone de contato
     * @param email endereço de e-mail
     * @param cargo nome do cargo associado ao funcionário
     * @param usuario login utilizado para acessar o sistema
     * @param senha senha informada para cadastro ou atualização;
     *              não é preenchida na conversão de funcionários cadastrados
     * @param status situação atual do funcionário
     */
    public record Funcionario(Integer codigo, String nome, String cpf,
            String telefone, String email, String cargo, String usuario,
            String senha, String status) {}

    /**
     * Lista todos os funcionários cadastrados no sistema.
     * <p>
     * Converte cada entidade encontrada para o formato {@link Funcionario},
     * utilizado na apresentação e manipulação dos dados.
     *
     * @return lista de funcionários convertidos;
     *         retorna uma lista vazia caso não existam registros
     */
    public List<Funcionario> listar() {
        return funcionarios.findAll().stream().map(this::converter).toList();
    }

    /**
     * Cadastra um novo funcionário ou atualiza os dados de um funcionário
     * existente.
     * <p>
     * Valida os campos obrigatórios e verifica se o login informado já
     * pertence a outro usuário. Cria ou atualiza o usuário vinculado,
     * define sua situação de acesso e, quando uma senha é informada,
     * gera seu hash por meio da classe {@link Senha}.
     * <p>
     * Também associa o funcionário ao cargo selecionado e persiste
     * suas informações. Todas as operações são executadas dentro
     * de uma única transação.
     *
     * @param id identificador do funcionário que será atualizado;
     *           nulo para cadastrar um novo funcionário
     * @param dados informações do funcionário que será salvo
     * @return dados do funcionário após a persistência, convertidos
     *         para o formato {@link Funcionario}
     * @throws IllegalArgumentException se algum campo obrigatório
     *         estiver vazio, se o login já pertencer a outro usuário
     *         ou se o cargo informado não for encontrado
     */
    @Transactional
    public Funcionario salvar(Integer id, Funcionario dados) {
        obrigatorio(dados.nome(), "nome");
        obrigatorio(dados.cpf(), "CPF");
        obrigatorio(dados.usuario(), "usuário");
        if (id == null) {
            obrigatorio(dados.senha(), "senha");
        }

        FuncionarioEntity f = id == null ? new FuncionarioEntity() : buscar(id);
        UsuarioEntity u = id == null ? new UsuarioEntity() : f.getUsuario();

        usuarios.findByLogin(dados.usuario())
                .filter(outro -> !outro.getId().equals(u.getId()))
                .ifPresent(outro -> {
                    throw new IllegalArgumentException("Esse usuário já existe.");
                });

        u.setLogin(dados.usuario());
        u.setAtivo("ativo".equals(dados.status()));
        if (dados.senha() != null && !dados.senha().isBlank()) {
            u.setSenhaHash(Senha.gerar(dados.senha()));
        }
        usuarios.save(u);

        f.setUsuario(u);
        f.setCargo(cargos.findByNome(dados.cargo()).orElseThrow(
                () -> new IllegalArgumentException("Selecione um cargo.")));
        f.setNome(dados.nome());
        f.setCpf(dados.cpf());
        f.setTelefone(dados.telefone());
        f.setEmail(dados.email());
        f.setStatus(dados.status());

        return converter(funcionarios.save(f));
    }

    /**
     * Alterna a situação de um funcionário entre ativo e inativo.
     * <p>
     * Quando o funcionário não está ativo, altera seu status para ativo.
     * Caso contrário, altera para inativo. A mesma situação é aplicada
     * ao usuário vinculado, sincronizando o controle de acesso.
     *
     * @param id identificador do funcionário cuja situação será alterada
     * @throws IllegalArgumentException se o funcionário não for encontrado
     */
    @Transactional
    public void alternarStatus(Integer id) {
        FuncionarioEntity f = buscar(id);
        boolean ativar = !"ativo".equals(f.getStatus());
        f.setStatus(ativar ? "ativo" : "inativo");
        f.getUsuario().setAtivo(ativar);
        usuarios.save(f.getUsuario());
        funcionarios.save(f);
    }

    /**
     * Busca um funcionário pelo seu identificador.
     *
     * @param id identificador do funcionário procurado
     * @return entidade do funcionário encontrado
     * @throws IllegalArgumentException se não existir funcionário
     *         com o identificador informado
     */
    private FuncionarioEntity buscar(Integer id) {
        return funcionarios.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Funcionário não encontrado."));
    }

    /**
     * Verifica se um campo obrigatório foi preenchido.
     * <p>
     * Considera inválidos valores nulos ou compostos apenas por espaços
     * em branco.
     *
     * @param valor conteúdo informado para o campo
     * @param campo nome do campo utilizado na mensagem de validação
     * @throws IllegalArgumentException se o valor for nulo ou estiver em branco
     */
    private void obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Preencha o campo " + campo + ".");
        }
    }

    /**
     * Converte uma entidade de funcionário para o record {@link Funcionario}.
     * <p>
     * Recupera os dados do funcionário, do cargo e do usuário vinculado.
     * O campo de senha é definido como nulo para não expor informações
     * relacionadas à autenticação na representação retornada.
     *
     * @param f entidade do funcionário que será convertida
     * @return representação dos dados do funcionário no formato {@link Funcionario}
     */
    private Funcionario converter(FuncionarioEntity f) {
        return new Funcionario(f.getId(), f.getNome(), f.getCpf(), f.getTelefone(),
                f.getEmail(), f.getCargo().getNome(), f.getUsuario().getLogin(),
                null, f.getStatus());
    }
}