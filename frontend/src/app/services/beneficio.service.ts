import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficio, TransferenciaRequest } from '../models/beneficio.model';

@Injectable({
providedIn: 'root'
})
export class BeneficioService {
private apiUrl = 'http://localhost:8080/api/v1/beneficios';

constructor(private http: HttpClient) {}

  listar(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.apiUrl);
  }

  transferir(dados: TransferenciaRequest): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/transferencia`, dados);
  }

  criar(beneficio: Partial<Beneficio>): Observable<Beneficio> {
      return this.http.post<Beneficio>(this.apiUrl, beneficio);
  }

  excluir(id: number): Observable<void> {
      return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  atualizar(id: number, beneficio: Partial<Beneficio>): Observable<Beneficio> {
      return this.http.put<Beneficio>(`${this.apiUrl}/${id}`, beneficio);
    }
}
