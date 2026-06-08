<div align="center">

# 🏆 Gerenciador de Torneios

### Aplicativo Android Nativo para Gerenciamento Completo de Competições Esportivas e eSports

![Status](https://img.shields.io/badge/Status-Em_Desenvolvimento-yellow?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room_Database-4285F4?style=for-the-badge&logo=google&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min_SDK-API_26-brightgreen?style=for-the-badge)
![Licença](https://img.shields.io/badge/Licença-MIT-blue?style=for-the-badge)

</div>

---

## 📌 Sobre o Projeto

O Gerenciador de Torneios é um aplicativo Android Nativo desenvolvido em Java que centraliza toda a gestão de competições esportivas e de eSports em um único lugar.
Quem já organizou um campeonato na faculdade ou no bairro sabe a dor que é: listas de times anotadas em papel que se perdem, grupos de WhatsApp lotados de mensagens conflitantes sobre datas e resultados, planilhas improvisadas e informações espalhadas em vários lugares ao mesmo tempo. O Gerenciador de Torneios nasceu exatamente para resolver esse problema — reunindo em um único aplicativo tudo o que organizadores e atletas precisam para criar e configurar torneios por modalidade, montar elencos de times e atletas, acompanhar convites de participação e controlar cada etapa da competição diretamente do smartphone.
O projeto foi construído com foco em robustez de dados, experiência do usuário e internacionalização, servindo como base sólida para a evolução rumo a um ecossistema completo de gerenciamento de competições.

---

## Funcionalidades Principais

### CRUD Completo com Room Database
Persistência local robusta de **Torneios** e **Modalidades**, com isolamento total via DAOs dedicados. Todas as operações de criação, leitura, atualização e exclusão são executadas fora da thread principal, garantindo fluidez na interface.

### Internacionalização (i18n)
Suporte nativo a múltiplos idiomas com adaptação automática ao idioma configurado no dispositivo:
- 🇺🇸 **Inglês** — strings padrão em `res/values/strings.xml`
- 🇧🇷 **Português (Brasil)** — strings localizadas em `res/values-pt-rBR/strings.xml`

### Experiência de Usuário (UX) Avançada
- **Long Press (Clique Longo):** Dispara um Menu de Ação Contextual com opções rápidas de **Editar** e **Excluir** diretamente no item da lista
- **AlertDialogs Customizados:** Confirmação obrigatória antes de qualquer exclusão, prevenindo perdas acidentais de dados
- **Validação em Tempo Real:** Campos obrigatórios são verificados ao submeter formulários, com feedback imediato via `Toast` personalizado e localizado
- **DatePickerDialog:** Seleção visual de datas diretamente na interface, sem digitação manual

### Configurações com SharedPreferences
Opção integrada de **preenchimento automático com dados mockados** para agilizar testes de interface, persistida entre sessões via `SharedPreferences`.

### Componentes Customizados
- `RecyclerViews` com `Adapters` personalizados para listagem eficiente de torneios, times e atletas
- Navegação fluida com suporte ao botão **Up** (seta de retorno) integrado à `ActionBar` em todas as sub-`Activities`

---

## Arquitetura do Banco de Dados

O banco de dados utiliza **Room Database (Versão 2)** com `TypeConverters` para persistência de `LocalDate` e relacionamentos com **Chave Estrangeira** e **exclusão em cascata (Cascade Delete)**.

### Diagrama de Entidades

```
Modalidade (1) ────────── (N) Torneio (1) ────────── (N) Time (1) ────────── (N) Atleta
   id                          id                          id                        id
   nome                        nome                        nome                      nome
                               categoria                   torneioId [FK]            timeId [FK]
                               faseGrupos
                               dataInicio
                               status
                               modalidadeId [FK]
```

### Valores aceitos pelo campo `status` (Torneio)

| Valor | Descrição |
|---|---|
| `CRIADO` | Torneio recém-cadastrado, aguardando configuração |
| `CONVITE_PENDENTE` | Convite de participação enviado, aguardando resposta |
| `CONVITE_ACEITO` | Participação no torneio confirmada |
| `CONVITE_RECUSADO` | Convite de participação rejeitado |

### Anotação do Database (Room)

```java
@Database(
    entities = {
        Modalidade.class,
        Torneio.class,
        Time.class,
        Atleta.class
    },
    version = 2,
    exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract ModalidadeDao modalidadeDao();
    public abstract TorneioDao    torneioDao();
    public abstract TimeDao       timeDao();
    public abstract AtletaDao     atletaDao();
}
```

### Exemplo de Chave Estrangeira com Cascade Delete

```java
@Entity(
    tableName = "torneio",
    foreignKeys = @ForeignKey(
        entity = Modalidade.class,
        parentColumns = "id",
        childColumns = "modalidadeId",
        onDelete = ForeignKey.CASCADE
    )
)
public class Torneio {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nome;
    public String categoria;
    public boolean faseGrupos;
    public LocalDate dataInicio;
    public String status;

    @ColumnInfo(index = true)
    public int modalidadeId;
}
```

### TypeConverter para `LocalDate`

```java
public class Converters {
    @TypeConverter
    public static LocalDate fromTimestamp(String value) {
        return value == null ? null : LocalDate.parse(value);
    }

    @TypeConverter
    public static String dateToTimestamp(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
```

---

## Roadmap

```
[✅] CRUD completo de Torneios e Modalidades com Room
[✅] Internacionalização (EN / PT-BR)
[✅] Menu contextual por Long Press (Editar / Excluir)
[✅] AlertDialogs de confirmação de exclusão
[✅] Validação de campos e Toasts localizados
[✅] SharedPreferences com dados mockados para testes
[✅] DatePickerDialog integrado
[ ] HomeActivity — Dashboard com 3 fluxos: Novo Torneio, Convites e Eventos Futuros
[ ] Gerenciamento dinâmico de elencos (Times + Atletas em lote por torneio)
[ ] Sistema de Monitoramento de Convites (Aceitar / Recusar via card)
[ ] Movimentação automática de torneios aceitos para "Eventos Futuros"
```

---

## ▶️ Como Executar o Projeto

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) (Hedgehog ou superior recomendado)
- Android SDK com **API 26** ou superior instalado
- Emulador configurado ou dispositivo físico com **Android 8.0+** conectado via USB

---

### Passo 1 — Clone o repositório

```bash
git clone https://github.com/seu-usuario/gerenciador-de-torneios.git
```

---

### Passo 2 — Abra no Android Studio

1. Inicie o **Android Studio**
2. Na tela de boas-vindas, clique em **"Open"**
3. Navegue até a pasta clonada e selecione o diretório raiz do projeto
4. Aguarde o Android Studio indexar o projeto e o **Gradle sync** ser concluído automaticamente

---

### Passo 3 — Configure o emulador (se necessário)

1. Acesse **Tools → Device Manager**
2. Clique em **"Create Device"** e selecione um hardware (ex: Pixel 6)
3. Escolha uma imagem do sistema com **API 26 ou superior**
4. Finalize e inicie o emulador

---

### Passo 4 — Execute o aplicativo

1. Selecione o dispositivo ou emulador desejado na barra superior do Android Studio
2. Clique no botão **▶ Run** (ou use o atalho `Shift + F10`)
3. O app será compilado e instalado automaticamente no dispositivo selecionado

---

## Stack Tecnológica

| Categoria | Tecnologia |
|---|---|
| Linguagem | Java |
| Plataforma | Android Nativo (API 26+) |
| Persistência Local | Room Database (SQLite) |
| Datas | `java.time.LocalDate` (nativo API 26) |
| Interface | XML Layouts — ConstraintLayout, LinearLayout |
| Listas | RecyclerView com Adapters customizados |
| Preferências | SharedPreferences |
| Diálogos | AlertDialog, DatePickerDialog |


<div align="center">

Desenvolvido por **Gabriel Cecilio Menezes**

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](www.linkedin.com/in/gabriel-cecilio-bb938035b)

</div>
