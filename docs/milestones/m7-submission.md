# M7 Submission: Slightly Different

**Group:** Worked Alone, Radin Gumban

**Tools:** I decided to do things sligthly different. I decided to not use a coding agent,
and decided to manually fill in SwingView and the other View need for this milestone. However,
in case this assignment needs some use of AI, I decided to use ChatGPT for some debugging fixes
and also helping with brainstorming with figuring out how Java Swing worked.

**Other View:** I decided to use a simple terminal view with different ANSI colors, in like 
a Chritmas theme. White is considered to be colored in Red, and Black is colored in Green.

**Runs:** Since I didn't use a coding agent, there weren't any runs that I generated with this.

**AGENTS.md** Again, I didn't use a coding agent, but I did use ChatGPT for brainstorming. What I asked
was for ideas or starting points when I got stuck like "How am I able to call this reference to make this work?"
in a broad manner. I also used it for debugging as well, when the graphical view wasn't working what
I expected it do

**Review:** I've decided to choose three methods that decided how this view works, and why it's important
The first one is SwingView.java on line 187, which is the method handleSquareClick. This method determines
what the clicked square should do, either it be choosen as a selected piece, whether it is where the piece moves, etc.
It will also show its possible highlighted moves as well.

The second and third ones are mostly graphical ones/appearance methods. The first one is the override for render, on line 173.
Here, we are not allowed to run controller.runLoop, because we could use ActionListener in Swing to determine the PlayerAction
for the game. What this does is that squares[row][col], which is a bunch of JButtons, are set with the PieceGylphs used for
the EmojiView. It's a corner cut, but it was efficient for me because I didn't need to search images for each of the 
chess pieces, both Black and White.

The third method is removeHighlights(). Usually, when a piece is clicked on, the legalmoves for that piece appear in a blue
color. This also means it changes the color of those buttons so that it could appear for the user. This method removes the highlights
after the piece has been moved. This just reverts it back to its original color. That way, the chess board won't become blue
eventually.

**Comparison:** Here are the questions listed below and their answers

- **Half-Finshed Move State:** The selected square is lived in a field in SwingView.
The official line for it is: private Position selectedSquarePosition, on line 35

- **How each view finds its Legal Moves:** It is the method legalMovesForSelectedPieceList
appearing on line 211.

- **What it does it do on promotion:** It will call the PlayerAction call for handle, in which
it will handle promotionn similar to what it handles when ConsoleView has been used for

- **Things Easier to Change:** Considering this wasn't generated, but things that are easier
to change are the ones that are mostly appearance wise, like the color of the squares
and or the images of the pieces. They can be different colors and or sizes.

**Applied:** Didn't really have any generated things, since this was done manually.

**Debugger Evidence:** I had an issue that had to do with the view of the pieces. Apparently,
it was viewed in a way in that the highlighted legal moves corresponded in a different point
of view that what the user is actually seeing. I traced the code and add breakpoints in the method
that initialized the buttons, and realized that the way is created is different than the board
array and how it is created. So I changed it and fixed it so that the highlighted legal
moves correctly.