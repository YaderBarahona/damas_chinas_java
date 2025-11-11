# 📚 INSTRUCCIONES PARA USAR LA DOCUMENTACIÓN

## Archivos Generados

Se han creado los siguientes archivos de documentación:

### 1. **DOCUMENTACION_EXTERNA.md** ⭐
   - **Tipo:** Documento principal (Markdown)
   - **Contenido completo:**
     - Objetivo del problema
     - Descripción del problema
     - Análisis y justificación del UML
     - Descripción detallada de todas las clases
     - Limitaciones del programa
     - Datos de prueba (18 casos)
     - Manual del usuario completo

### 2. **UML_DIAGRAMA.puml** 🎨
   - **Tipo:** Código PlantUML
   - **Contiene:** Diagrama UML completo con 32 clases y todas las relaciones

### 3. **UML_DIAGRAMA_MERMAID.md** 🔷
   - **Tipo:** Código Mermaid
   - **Contiene:** Versión alternativa del diagrama UML

### 4. **INSTRUCCIONES_DOCUMENTACION.md** 📖
   - **Tipo:** Este archivo
   - **Contiene:** Guía rápida de uso

---

## 🚀 Cómo Convertir el Documento a Word

### Opción 1: Usando Microsoft Word (Más fácil)

1. **Abrir el archivo:**
   - Abre `DOCUMENTACION_EXTERNA.md` con un editor de texto
   - Selecciona todo el contenido (Ctrl+A) y copia (Ctrl+C)

2. **Pegar en Word:**
   - Abre Microsoft Word
   - Crea un documento nuevo
   - Pega el contenido (Ctrl+V)
   - Word reconocerá automáticamente el formato Markdown

3. **Aplicar formato:**
   - Word convertirá automáticamente # en títulos
   - Ajusta estilos si es necesario
   - Guarda como `.docx`

### Opción 2: Usando Pandoc (Más profesional)

**Instalar Pandoc:**
```bash
# Ubuntu/Debian
sudo apt install pandoc

# Windows (con Chocolatey)
choco install pandoc

# macOS
brew install pandoc
```

**Convertir a Word:**
```bash
cd /home/user/damas_chinas_java
pandoc DOCUMENTACION_EXTERNA.md -o DOCUMENTACION_EXTERNA.docx
```

**Convertir a PDF:**
```bash
pandoc DOCUMENTACION_EXTERNA.md -o DOCUMENTACION_EXTERNA.pdf
```

### Opción 3: Usando Conversores Online

1. Ve a: https://www.markdowntoword.com
2. Sube `DOCUMENTACION_EXTERNA.md`
3. Descarga el archivo `.docx`

**Alternativas:**
- https://cloudconvert.com/md-to-docx
- https://products.aspose.app/words/conversion/md-to-docx

---

## 🎨 Cómo Generar los Diagramas UML como Imagen

### Método 1: PlantUML Online (Recomendado)

1. **Abrir PlantUML Online:**
   - Ve a: https://www.plantuml.com/plantuml/uml/

2. **Copiar código:**
   - Abre `UML_DIAGRAMA.puml`
   - Copia todo el contenido

3. **Generar imagen:**
   - Pega el código en el editor online
   - La imagen se generará automáticamente
   - Click derecho → "Guardar imagen como"
   - Guarda como `diagrama_uml.png`

### Método 2: Mermaid Live Editor

1. **Abrir Mermaid Live:**
   - Ve a: https://mermaid.live

2. **Copiar código:**
   - Abre `UML_DIAGRAMA_MERMAID.md`
   - Copia solo el bloque de código dentro de \`\`\`mermaid ... \`\`\`

3. **Generar imagen:**
   - Pega el código en el editor
   - Click en "Actions" → "PNG" o "SVG"
   - Descarga la imagen

### Método 3: VS Code (Para desarrolladores)

**Instalar extensiones:**
- PlantUML: `jebbs.plantuml`
- Mermaid: `bierner.markdown-mermaid`

**Generar desde PlantUML:**
1. Abre `UML_DIAGRAMA.puml` en VS Code
2. Presiona `Alt+D` para previsualizar
3. Click derecho → "Export Current Diagram"
4. Selecciona formato (PNG, SVG, PDF)

**Generar desde Mermaid:**
1. Abre `UML_DIAGRAMA_MERMAID.md` en VS Code
2. Presiona `Ctrl+Shift+V` para previsualizar
3. El diagrama se mostrará renderizado

### Método 4: Instalar PlantUML Localmente

**Requisitos:**
- Java instalado
- Graphviz instalado

**En Linux/macOS:**
```bash
# Instalar Graphviz
sudo apt install graphviz  # Ubuntu/Debian
brew install graphviz      # macOS

# Descargar PlantUML
wget http://sourceforge.net/projects/plantuml/files/plantuml.jar/download -O plantuml.jar

# Generar imagen
java -jar plantuml.jar UML_DIAGRAMA.puml
```

Esto generará `UML_DIAGRAMA.png` en la misma carpeta.

---

## 📝 Cómo Insertar el Diagrama en Word

### Método 1: Copiar/Pegar

1. Genera la imagen del diagrama (ver arriba)
2. Abre el archivo Word de documentación
3. En la sección "3. ANÁLISIS Y DIAGRAMA"
4. Inserta → Imagen → Selecciona el archivo `diagrama_uml.png`
5. Ajusta el tamaño para que sea legible

### Método 2: Enlazar desde archivo

1. En Word, ve a Insertar → Imagen → Desde archivo
2. Selecciona `diagrama_uml.png`
3. Ajusta el tamaño (recomendado: página completa horizontal)

---

## 📊 Estructura Final Recomendada

Tu carpeta debería verse así:

```
damas_chinas_java/
├── src/                              # Código fuente
├── DOCUMENTACION_EXTERNA.md          # Documento principal ⭐
├── DOCUMENTACION_EXTERNA.docx        # Versión Word (generada)
├── UML_DIAGRAMA.puml                 # Código PlantUML
├── UML_DIAGRAMA_MERMAID.md           # Código Mermaid
├── diagrama_uml.png                  # Imagen del diagrama (generada)
└── INSTRUCCIONES_DOCUMENTACION.md    # Este archivo
```

---

## ✅ Lista de Verificación (Checklist)

Antes de entregar la documentación, verifica:

- [ ] Documento principal generado (`DOCUMENTACION_EXTERNA.md`)
- [ ] Documento convertido a Word (`.docx`)
- [ ] Diagrama UML generado como imagen (`.png` o `.svg`)
- [ ] Diagrama insertado en el documento Word
- [ ] Revisado todas las secciones del documento:
  - [ ] 1. Objetivo del problema
  - [ ] 2. Descripción del problema
  - [ ] 3. Análisis y diagrama UML
  - [ ] 3.1 Justificación del UML
  - [ ] 3.2 Descripción de clases (32 clases)
  - [ ] 4. Limitaciones del programa
  - [ ] 5. Datos de prueba
  - [ ] 6. Manual del usuario
- [ ] Verificado que todas las imágenes sean legibles
- [ ] Revisado ortografía y formato

---

## 🎯 Recomendaciones Finales

### Para una presentación profesional:

1. **Usa PlantUML para el diagrama principal:**
   - Ofrece mejor calidad y más detalles
   - Formato vectorial (SVG) se escala sin perder calidad

2. **Exporta en alta resolución:**
   - Si usas PNG, genera en resolución alta (300 DPI)
   - Mejor aún: usa SVG y conviértelo a PDF

3. **Ajusta el diagrama en Word:**
   - Coloca el diagrama en orientación horizontal (Landscape)
   - Usa página completa para mayor legibilidad
   - Considera dividir en varios diagramas si es muy grande

4. **Revisa el formato:**
   - Títulos con jerarquía clara (Título 1, 2, 3)
   - Tablas bien formateadas
   - Código con fuente monoespaciada
   - Numeración de páginas

5. **Agrega índice automático en Word:**
   - Referencias → Tabla de contenido → Automática

---

## 🆘 Problemas Comunes y Soluciones

### Problema: "El diagrama es muy grande para leer"

**Solución:**
- Divide el diagrama en varios:
  - Un diagrama por paquete
  - Un diagrama de vista general (solo paquetes)
  - Diagramas de secuencia para flujos específicos
- Usa zoom en la imagen
- Genera en formato SVG para escalar sin perder calidad

### Problema: "Pandoc no funciona"

**Solución:**
- Verifica la instalación: `pandoc --version`
- Asegúrate de estar en la carpeta correcta
- Usa rutas absolutas en lugar de relativas

### Problema: "PlantUML da error"

**Solución:**
- Verifica que Java esté instalado: `java -version`
- Instala Graphviz: Requerido para renderizar
- Usa la versión online si falla la local

### Problema: "El formato Markdown se ve mal en Word"

**Solución:**
- Usa Pandoc en lugar de copiar/pegar directo
- O revisa manualmente los estilos en Word
- Aplica estilos de título consistentemente

---

## 📧 Contacto

Si tienes problemas con la documentación, revisa:
1. Este archivo de instrucciones
2. Los comentarios en el documento principal
3. La sección de referencias al final del documento

---

## 🎓 Recursos Adicionales

### Para PlantUML:
- **Documentación oficial:** https://plantuml.com
- **Ejemplos:** https://real-world-plantuml.com
- **Guía de sintaxis:** https://plantuml.com/class-diagram

### Para Mermaid:
- **Documentación oficial:** https://mermaid.js.org
- **Live Editor:** https://mermaid.live
- **Guía de diagramas de clases:** https://mermaid.js.org/syntax/classDiagram.html

### Para Markdown:
- **Guía básica:** https://www.markdownguide.org
- **Cheatsheet:** https://github.com/adam-p/markdown-here/wiki/Markdown-Cheatsheet

### Para Pandoc:
- **Manual oficial:** https://pandoc.org/MANUAL.html
- **Demos:** https://pandoc.org/demos.html

---

**¡Listo!** Ahora tienes toda la documentación lista para entregar. 🎉

Si necesitas hacer cambios, edita los archivos `.md` y `.puml` y vuelve a generar las salidas.
