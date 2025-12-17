import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BeneficioService } from './services/beneficio.service';
import { Beneficio, TransferenciaRequest } from './models/beneficio.model';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  beneficios: Beneficio[] = [];

  transferencia: TransferenciaRequest = {
    origemId: 0,
    destinoId: 0,
    valor: 0
  };

  mensagem: string = '';
  erro: boolean = false;

  constructor(private service: BeneficioService) {}

  ngOnInit(): void {
    this.carregarDados();
  }

  carregarDados(): void {
    this.service.listar().subscribe({
      next: (dados) => this.beneficios = dados,
      error: (e: any) => console.error('Erro ao carregar', e)
    });
  }

  realizarTransferencia(): void {
    this.mensagem = '';
    this.erro = false;

    if (this.transferencia.origemId === this.transferencia.destinoId) {
      this.mensagem = 'Origem e Destino não podem ser iguais.';
      this.erro = true;
      return;
    }

    this.service.transferir(this.transferencia).subscribe({
      next: () => {
        this.mensagem = 'Transferência realizada com sucesso!';
        this.erro = false;
        this.carregarDados();
        this.transferencia.valor = 0;
      },
      error: (err: any) => {
        this.erro = true;
        this.mensagem = err.error?.message || 'Erro ao realizar transferência.';
      }
    });
  }
  novoBeneficio: any = {
        id: null,
        nome: '',
        descricao: '',
        valor: 0
      };


    criarBeneficio(): void {
        if (!this.novoBeneficio.nome || this.novoBeneficio.valor <= 0) {
          this.mensagem = 'Preencha nome e valor corretamente.';
          this.erro = true;
          return;
        }

        this.service.criar(this.novoBeneficio).subscribe({
          next: () => {
            this.mensagem = 'Benefício criado com sucesso!';
            this.erro = false;
            this.carregarDados();
            this.novoBeneficio = { nome: '', descricao: '', valor: 0 };
          },
          error: (e) => this.tratarErro(e)
        });
      }

      salvarBeneficio(): void {
          if (!this.novoBeneficio.nome || this.novoBeneficio.valor <= 0) {
            this.mensagem = 'Preencha nome e valor corretamente.';
            this.erro = true;
            return;
          }

          if (this.novoBeneficio.id) {
            this.service.atualizar(this.novoBeneficio.id, this.novoBeneficio).subscribe({
              next: () => {
                this.mensagem = 'Benefício atualizado com sucesso!';
                this.erro = false;
                this.limparFormulario();
                this.carregarDados();
              },
              error: (e) => this.tratarErro(e)
            });
          } else {
            this.service.criar(this.novoBeneficio).subscribe({
              next: () => {
                this.mensagem = 'Benefício criado com sucesso!';
                this.erro = false;
                this.limparFormulario();
                this.carregarDados();
              },
              error: (e) => this.tratarErro(e)
            });
          }
        }

        editarBeneficio(b: Beneficio): void {
          this.novoBeneficio = { ...b };
          this.mensagem = 'Editando: ' + b.nome;
          this.erro = false;
        }

        limparFormulario(): void {
          this.novoBeneficio = { id: null, nome: '', descricao: '', valor: 0 };
          this.mensagem = '';
        }

      excluirBeneficio(id: number): void {
        if(!confirm('Tem certeza que deseja excluir?')) return;

        this.service.excluir(id).subscribe({
          next: () => {
            this.mensagem = 'Benefício excluído!';
            this.erro = false;
            this.carregarDados();
          },
          error: (e) => this.tratarErro(e)
        });
      }

      private tratarErro(err: any): void {
        this.erro = true;
        this.mensagem = err.error?.message || 'Ocorreu um erro.';
      }
}
