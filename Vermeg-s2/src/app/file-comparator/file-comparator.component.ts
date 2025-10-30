import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-file-comparator',
  templateUrl: './file-comparator.component.html',
  styleUrls: ['./file-comparator.component.css']
})
export class FileComparatorComponent implements OnInit {
  jarFiles: string[] = [];
  missingJars: string[] = [];
  showMissingJars: boolean = false; // Variable pour gérer l'affichage des JARs manquants
  earFilePath: string = 'C:/Users/imen/Documents/MegaCommon.ear';
  successMessage: string | undefined;
  showModal: boolean = false;
  selectedEarFile: File | null = null;
  contentToAdd: string = '';


  
  openModal() {
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.contentToAdd = ''; // Clear the content input when closing the modal

  }
  constructor(private http: HttpClient) { }

  
  ngOnInit(): void {
    // this.getJarNamesFromEAR();
   
  }
  
/*  handleClick (){
    console.log("Testing ....")
  }*/
  getJarNamesFromEAR() {
    const apiUrl = 'http://localhost:8090/manifest/jars'; // Mettez à jour avec votre URL d'API appropriée

    this.http.get<string[]>(apiUrl).subscribe(
      jarNames => {
        
        this.jarFiles = jarNames;
      },
      error => {
        console.error('Une erreur s\'est produite lors de la récupération des noms de fichiers JAR :', error);
      }
    );
  }
  onFileSelected(event: Event): void {
    const inputElement = event.target as HTMLInputElement;
    const files = inputElement.files;
    if (files && files.length > 0) {
      // Assuming the user selects only one file, get the first file
      this.selectedEarFile = files[0];
    }
  }
  clearSelectedFile(): void {
    this.selectedEarFile = null;
  }

  listMissingJars(): void {
    const apiUrl = 'http://localhost:8090/manifest/missing-jars';
    if (!this.selectedEarFile) {
      console.error('No EAR file selected.');
      return;
    }
  
    const formData = new FormData();
    formData.append('earFile', this.selectedEarFile);
  
    this.http.post<string[]>(apiUrl, formData).subscribe(
      (missingJars: string[]) => {
        console.log('Response from API:', missingJars);
        this.missingJars = missingJars;
        this.showMissingJars = true;
      },
      (error: any) => {
        console.error('An error occurred while listing missing JARs:', error);
      }
    );
  }
  
  
  loadMissingJarsEar(): void {
    const apiUrl = 'http://localhost:8090/manifest/missingear';

    this.http.get<string[]>(apiUrl).subscribe(
      (jars: string[]) => {
        this.jarFiles = jars;
      },
      (error: any) => {
        console.error('Une erreur s\'est produite lors de la récupération des fichiers JAR manquants :', error);
      }
    );
  }
  loadMissingJarsManifest(): void {
    const apiUrl = 'http://localhost:8090/manifest/missingmanifest';

    this.http.get<string[]>(apiUrl).subscribe(
      (jars: string[]) => {
        this.jarFiles = jars;
      },
      (error: any) => {
        console.error('Une erreur s\'est produite lors de la récupération des fichiers JAR manquants :', error);
      }
    );
  }
  

  addContentToEarManifest() {
    const apiUrl = 'http://localhost:8090/manifest/addJar'; // Mettez à jour avec votre URL d'API appropriée
    const content = this.contentToAdd;

    this.http.post<string>(apiUrl, content).subscribe(
      response => {
        console.log(response); // Réponse du serveur (succès ou erreur)
      },
      error => {
        console.error('An error occurred while adding content to the EAR manifest:', error);
      }
    );
  }
  
}
