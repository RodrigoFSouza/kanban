package com.example.demo.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.example.demo.domain.entities.Secretaria;
import com.example.demo.domain.exceptions.EntityNotFoundException;
import com.example.demo.domain.graphql.inputs.PaginacaoInput;
import com.example.demo.domain.graphql.inputs.SecretariaFiltro;
import com.example.demo.domain.graphql.inputs.SecretariaInput;
import com.example.demo.domain.graphql.outputs.Paginacao;
import com.example.demo.domain.mappers.PageMapper;
import com.example.demo.repositories.SecretariaRepository;
import com.example.demo.services.impl.SecretariaServiceImpl;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecretariaServiceTest {

    @Mock
    private SecretariaRepository secretariaRepository;

    @Mock
    private PageMapper pageMapper;

    @InjectMocks
    private SecretariaServiceImpl secretariaService;

    private Secretaria secretaria;
    private SecretariaInput secretariaInput;
    private PaginacaoInput paginacaoInput;
    private SecretariaFiltro filtro;

    @BeforeEach
    void setUp() {
        secretaria = Secretaria.builder()
                .id(1L)
                .nome("Secretaria de Educação")
                .email("educacao@gov.br")
                .build();

        secretariaInput = new SecretariaInput();
        secretariaInput.setNome("Secretaria de Educação");
        secretariaInput.setEmail("educacao@gov.br");

        paginacaoInput = new PaginacaoInput(0, 10);
        filtro = new SecretariaFiltro(null, null);
    }

    @Test
    void buscarTodasSecretarias() {
        Page<Secretaria> page = new PageImpl<>(Arrays.asList(secretaria));
        Paginacao<Secretaria> paginacao = new Paginacao<>(Arrays.asList(secretaria), 1L, 1);

        when(secretariaRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(pageMapper.toPaginacao(page)).thenReturn(paginacao);

        Paginacao<Secretaria> resultado = secretariaService.buscarTodasSecretarias(filtro, paginacaoInput);

        assertNotNull(resultado);
        assertEquals(1, resultado.conteudo().size());
        assertEquals(secretaria.getNome(), resultado.conteudo().get(0).getNome());
        verify(secretariaRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
        verify(pageMapper, times(1)).toPaginacao(page);
    }

    @Test
    void buscarSecretaria() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.of(secretaria));

        Secretaria resultado = secretariaService.buscarSecretaria(1L);

        assertNotNull(resultado);
        assertEquals(secretaria.getId(), resultado.getId());
        assertEquals(secretaria.getNome(), resultado.getNome());
        assertEquals(secretaria.getEmail(), resultado.getEmail());
        verify(secretariaRepository, times(1)).findById(1L);
    }

    @Test
    void buscarSecretariaNaoEncontrada() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> secretariaService.buscarSecretaria(1L)
        );

        assertEquals("Secretaria não encontrada", exception.getMessage());
        verify(secretariaRepository, times(1)).findById(1L);
    }

    @Test
    void criarSecretaria() {
        when(secretariaRepository.save(any(Secretaria.class))).thenReturn(secretaria);

        Secretaria resultado = secretariaService.criarSecretaria(secretariaInput);

        assertNotNull(resultado);
        assertEquals(secretaria.getNome(), resultado.getNome());
        assertEquals(secretaria.getEmail(), resultado.getEmail());
        verify(secretariaRepository, times(1)).save(any(Secretaria.class));
    }

    @Test
    void atualizarSecretaria() {
        SecretariaInput inputAtualizado = new SecretariaInput();
        inputAtualizado.setNome("Secretaria de Saúde");
        inputAtualizado.setEmail("saude@gov.br");

        Secretaria secretariaAtualizada = Secretaria.builder()
                .id(1L)
                .nome("Secretaria de Saúde")
                .email("saude@gov.br")
                .build();

        when(secretariaRepository.findById(1L)).thenReturn(Optional.of(secretaria));
        when(secretariaRepository.save(any(Secretaria.class))).thenReturn(secretariaAtualizada);

        Secretaria resultado = secretariaService.atualizarSecretaria(1L, inputAtualizado);

        assertNotNull(resultado);
        assertEquals("Secretaria de Saúde", resultado.getNome());
        assertEquals("saude@gov.br", resultado.getEmail());
        verify(secretariaRepository, times(1)).findById(1L);
        verify(secretariaRepository, times(1)).save(any(Secretaria.class));
    }

    @Test
    void atualizarSecretariaNaoEncontrada() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> secretariaService.atualizarSecretaria(1L, secretariaInput)
        );

        assertEquals("Secretaria não encontrada", exception.getMessage());
        verify(secretariaRepository, times(1)).findById(1L);
        verify(secretariaRepository, never()).save(any());
    }

    @Test
    void deletarSecretaria() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.of(secretaria));
        doNothing().when(secretariaRepository).delete(secretaria);

        assertDoesNotThrow(() -> secretariaService.deletarSecretaria(1L));

        verify(secretariaRepository, times(1)).findById(1L);
        verify(secretariaRepository, times(1)).delete(secretaria);
    }

    @Test
    void deletarSecretariaNaoEncontrada() {
        when(secretariaRepository.findById(1L)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> secretariaService.deletarSecretaria(1L)
        );

        assertEquals("Secretaria não encontrada", exception.getMessage());
        verify(secretariaRepository, times(1)).findById(1L);
        verify(secretariaRepository, never()).delete((Secretaria) any());
    }
}
