import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class JarService {

  constructor(private http: HttpClient) { }

  getJarNamesFromEAR(earFilePath: string): Observable<string[]> {
    return this.http.get<string[]>('/api/jars', { params: { earFilePath } });
  }
}
