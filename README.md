# 🐍 Snake Game — Java

Un Snake classique en Java avec interface graphique Swing.

## Contrôles
- **Flèches directionnelles** ou **Z / Q / S / D** pour diriger le serpent
- **Entrée** pour rejouer après un Game Over

## Lancer le jeu

### Option 1 — Avec le .jar (Java 8+)
```
java -jar SnakeGame.jar
```

### Option 2 — Compiler et lancer manuellement
```bash
# Compiler
javac -d out src/SnakeGame.java

# Lancer
java -cp out SnakeGame

# Créer le jar (optionnel)
jar cfe SnakeGame.jar SnakeGame -C out .
```

## Prérequis
- Java 8 ou supérieur installé
- `java` disponible dans le PATH

## Fonctionnalités
- Interface graphique fluide avec antialiasing
- Serpent avec yeux animés selon la direction
- Nourriture avec effet de brillance
- Affichage du score et du meilleur score
- Écran de démarrage et écran Game Over
- Thème sombre moderne
