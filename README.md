# Compressor
## Základní informace
* program / command line příkaz pro provádění komprese souborů
* Java verze 17
* Gradle
* momentálně implementuje kompresi a dekompresi textu pomocí [Huffmanova kódování](#Huffmanovo-kódování) a [Run-length encoding](#run-length-encoding) pro standardní Unicode sadu znaků (0-255)
* obsahuje zjednodušený parser pro parsování příkazové řádky
* snadno rozšiřitelný
* k dispozici je také [Uživatelská dokumentace](#Uživatelská-dokumentace) s [příklady](#Příklady) a [Programátorská dokumentace (javadoc)](#dokumentace)
## Build a spuštění
* `gradle clean build run --args="-v -e examples/java_wiki.txt examples/java_wiki_compressed.txt"`
* `gradle clean build run --args="-h"` vypíše help message
## Dokumentace
* dokumentaci lze jednoduše vygenerovat příkazem `gradle javadoc`, pak stačí otevřít soubor [(build/docs/javadoc/index-all.html](build/docs/javadoc/index-all.html)
## CompressionStrategy Interface
* interface, jenž musí implementovat každý kompresní/dekompresní algoritmus
```java
interface CompressionStrategy {

  void execute(File inputFile, File outputFile) throws AlgorithmExecutionException;

}
```
## Parser
* jednoduchý parser pro parsování příkazové řádky a výběr algoritmu
* přijímá pouze  programátorem předem nadefinované Optiony
* na příkazové řádce může být pro úspěšné naparsování pouze jeden Option pro algoritmus
a jeden pro verbose output případně vytisknutí help na standardní výstup
* o samotné naparsování se stará metoda `parse()` která při neúspěchů vyhodí `ParsingException` výjimku, která je zachycena `catch` blokem a vypíše na standardní výstup příslušnou chybovou hlášku
```java
public class Parser {
  private final Map<Character, Option> definedOptions;
  private final Map<Character, CompressionStrategy> strategies;
  private File inputFile;
  private File outputFile;
  private boolean verbose;
}
```
## Rozšiřitelnost
* program je velice snadně rozšiřitelný, pro přidání nového algoritmu je třeba:
    * implementovat interface `CompressionStrategy`
    * přidat do parseru Option pro nový algoritmus
### Příklad
* Řekněmě, že chceme implementovat algoritmus pro kompresi obrázku do formátu JPEG
* Nejprve tedy napíšeme samotný algoritmus, který bude reprezentovaný třídou JPEGCompression, tedy:

```java

public class JPEGCompression implements CompressionStrategy{
    
    @Override
    public void execute(File inputFile, File outputFile){
        //body
    }
}
```
* dále v metodě `main()` třídy `Main` přidáme parseru definici Optionu pro tento algoritmus:
```java
//                      (strategy,alias,description,usage)
parser.addStrategyOption(new JPEGCompression(),'j',"compresses input image to JPEG format","[inputFile] <outputFile>");
```

* o zbytek se parser postará sám a nyní můžeme na příkazové řádce algoritmus zavolat například takto:
    * `-j inputFileName outputFileName -v`

# Huffmanovo kódování
    
## Huffmanův strom
Huffmanův strom je binární strom, v jehož listech se nachází všechny znaky, které se vyskytly ve vstupním souboru alespoň jednou. Váhou znaku pak rozumíme počet výskytů daného znaku ve vstupním souboru. Například vstupní data xxyz obsahují znaky x, y a z, přičemž x má váhu 2 a y i z mají váhu 1. Vnitřní uzly stromu neobsahují žádné znaky a jejich váha je rovna součtu vah obou jejich synů (každý vnitřní uzel má vždy oba syny).

Při stavbě stromu postupujeme následovně. Nejprve si připravíme všechny listy na základě analýzy vstupních dat a připravíme si z nich les jednoprvkových stromů. Dokud je v lese více než jeden strom, vezmeme vždy dva nejlehčí stromy z lesa, spojíme je pod nově vytvořený kořen (jehož váhu spočítáme jako součet vah listů) a vložíme jej zpět do lesa. Při spojování je uzel s menší váhou vždy vlevo.
Pokud při výběru uzlů má více uzlů stejnou váhu, aplikují se následující pravidla (v pořadí, ve kterém jsou napsána). Tato pravidla také rozhodují, který uzel by měl být připojen vlevo a který vpravo, pokud mají oba stejnou váhu.
* listy jsou lehčí než vnitřní uzly
* mezi listy mají přednost ty, které mají menší hodnotu v nich uloženého znaku
* mezi vnitřními uzly mají přednost ty, které vznikly dříve v průběhu algoritmu
## Kódování
Výstupní soubor má následující formát: hlavička, kódovací strom a zakódovaná data. Hlavička obsahuje 8 bytů s následujícími hodnotami:

`0x7B 0x68 0x75 0x7C 0x6D 0x7D 0x66 0x66`

Strom je zakódován v prefixové notaci, kde každý uzel je kódován jako 64-bitové číslo zakódované ve formátu Little Endian.
Každý uzel tedy zabírá právě 8B. Popis stromu je zakončen speciální sekvencí obsahující 8 nulových bytů, která nekóduje žádný uzel (slouží pouze jako ukončovací zarážka).

Vnitřní uzly mají následující formát:

* bit 0: obsahuje hodnotu 0, která indikuje, že jde o vnitřní uzel
* bity 1-55: obsahují spodních 55 bitů váhy daného uzlu
* bity 56-63: jsou nastaveny na 0

A listy jsou formátovány takto:

* bit 0: obsahuje hodnotu 1, která indikuje, že jde o list
* bity 1-55: obsahují spodních 55 bitů váhy daného uzlu
* bity 56-63: 8-bitová hodnota znaku uloženého v daném listu

Kódování probíhá následovně. Každý znak ze vstupního souboru je zakódován do sekvence bitů, která odpovídá cestě
z kořene Huffmanova stromu do listu obsahující tentýž znak. Hrany směřující k levým synům jsou označeny symbolem 0 
a hrany směřující vpravo symbolem 1. Data se kódují jako bitový proud, neboť různé symboly mohou být kódovány různě dlouhými posloupnostmi bitů. Sekvence pro jednotlivé vstupní znaky se do výstupního bitového proudu skládají hned za sebe (ve stejném pořadí, v jakém byly ve vstupním souboru). Vzhledem k tomu, že do souboru lze zapisovat pouze po bytech, musí být celý bitový proud doplněn nulovými bity na nejbližší možný násobek osmi.

Například sekvence 1101 0010 0001 1010 111 bude kódována do tří bytů: 0x4B 0x58 0x07.

# Run-length encoding
RLE (run-length encoding) je bezeztrátová komprese, která kóduje vstupní data tak,
že kóduje posloupnosti stejných hodnot do dvojic (délka posloupnosti, hodnota).
Účinnost komprese je silně závislá na charakteru vstupních dat, která
musí obsahovat delší sekvence stejných znaků, jinak výrazně účinnost komprese klesá.
Vstupní soubor nesmí obsahovat čísla, poněvadž poté by při dekódování docházelo k nejednoznačnostem
# Uživatelská dokumentace
* projekt spravovaný Mavenem
* java verze 17
* snadný build pomocí `mvn -clean compile`
* program se ovládá skrz argumenty příkazové řádky
* při spuštění programu bez argumentů, nebo s argumentem `-h` program vypíše manuál k použití
## Příklady
* v rootu projektu se nachází adresář `examples` obsahující dva soubory pro demonstraci obou implementovaných algoritmů
### Huffmanovo kódování
* soubor `java_wiki.txt` obsahuje část anglické wikipedie o jazyce Java
* nejprve provedeme kompresi souboru 
    * `-v -e examples/java_wiki.txt examples/java_wiki_compressed.txt`
    * nyní se nám vytvoří komprese do souboru `examples/java_wiki_compressed.txt`
    * díky `-v` volbě vidíme, o kolik procent by soubor zmenšen
* nyní komprimovaný soubor opět dekomprimujeme zpět
    * `-v -d examples/java_wiki_compressed.txt examples/java_wiki_decompressed.txt`
    * komprimovaný soubor se nám dekomprimoval a jeho obsah by měl být stejný jako obsah původního
    * to můžeme snadno ověřit např. na unixovém systému:
        * `diff examples/java_wiki.txt examples/java_wiki_decompressed.txt`
### Run-length encoding
* soubor `rle.txt` obsahuje text vhodný pro kompresi tímto algoritmem
* nejprve provedeme kompresi souboru
    * `-v -r examples/rle.txt examples/rle_compressed.txt`
    * nyní se nám vytvoří komprese do souboru `examples/rle_compressed.txt`
    * díky `-v` volbě vidíme, o kolik procent by soubor zmenšen
* nyní komprimovaný soubor opět dekomprimujeme zpět
    * `-v -l examples/rle_compressed.txt examples/rle_decompressed.txt`
    * komprimovaný soubor se nám dekomprimoval a jeho obsah by měl být stejný jako obsah původního
    * to můžeme snadno ověřit např. na unixovém systému:
        * `diff examples/rle.txt examples/rle_decompressed.txt`
      
# Zdroje
* [Huffmanovo kódování](https://www.geeksforgeeks.org/huffman-coding-greedy-algo-3/)
* [Run-length encoding](https://en.wikipedia.org/wiki/Run-length_encoding)

# Design patterns
* aplikace používá návrhový vzor `Strategy` pro výběr kompresního algoritmu
* definuje interface [CompressionStrategy](src/main/java/cz/zapoctak/CompressionStrategy.java) s metodou `execute(File inputFile, File outputFile)`, která zkomprimuje/dekomprimuje vstupní soubor do výstupního.
```java
interface CompressionStrategy {
    
    void execute(File inputFile, File outputFile) throws AlgorithmExecutionException;

}
```
Po naparsování příkazové řádky se objektu třídy [CompressionStrategyContext](src/main/java/cz/zapoctak/CompressionStrategyContext.java) nastaví pomocí metody `setStrategy(CompressionStartegy strategy` naparsovaná strategie a následně se zavolá metoda `executeStrategy(File inputFile, File outputFile)`, která ze sebe zavolá metodu `execute(File inputFile, File outputFile)` konkrétní zvolené strategie viz. [main()](src/main/java/cz/zapoctak/Main.java)
```java
//main()
context.setStrategy(parser.getStrategy());
context.executeStrategy(inputFile, outputFile);
```
Nové strategie lze přidávat velmi jednoduše viz. [Rozšiřitelnost](#rozšiřitelnost)