# M8 Submission:

**Group:** Worked Alone, Radin Gumban

**Tools:** Again, I decided to not use a coding agent. However, I did use ChatGPT browser to do the code, using
the think option for a longer, yet better answer. What I did was just able to convert the workspace into a ZIP
file and then gave ChatGPT that as well as the link to the M8 Assignment.

**The Gap:** Technically, I did give ChatGPT basically the entire workspace, and gave it freedom to do what it needed
to do in order to get M8 working. However, the classes that did ChatGPT did change was Game.java, MoveGenerator.java in engine,
and in the model section, it changed Board.java, Move.java, and Pawn.java.

**Requests:** This was the exact request that I prompted to ChatGPT:

*So this is a zip file of the program that I'm currently making. It is a chess engine that has multiple views and such, and is working to the extend based on the project in the class that I'm currently, working. The maven tests prove that everything is correct and working, and any edge cases that might not be working in cases will be nullified or ignored for the simplicity of this case. What I want you to do is take a look at this link below:*

*https://goleador.github.io/CSC413/guide.html?d=assignments/m8-special-moves/handout*

*This is the upcoming assignment for this one. It talks about creating the castling and the en passant moves and adding them into the program without  breaking the other tests, keeping it green. It also takes about taking a position from FEN, and perft, which checks the depth of the current position of the game and its legal moves per depth. There are multiple rules on the website that further explain these things in detail, so read and take your time detailing this as well.*

*Now what I want you to do is to create methods or anything that adds to this program that handles en passant and castling without breaking any of the tests, following the rules of said moves and implementing them into the engine program, as well as making sure that we are able to load a position from FEN in the program and making the perft method as well, and putting these in context to the program without breaking the simple structure of it.*

*Also using the program as well, make these methods in the context and make them so that no new variables or anything as been added without my consent if you want it to add it if it further imporves the overall complexity of the program.*

*Take your time and think this through. Also, for DECISIONS.md and m8-submissions.md, I don't want you to tacke it. The main purpose of this assignment is to work with a coding agent, but since I don't want to add one into the program itself, I've decided to just ask you here. I know Codex and Claude do exist, but at this point in the program, I don't want to trouble myself into adding it here. So yeah, don't touch the md ones, because that's the one I've decided to do myself, as I want to know and ask questions on what you've written here and why it works and add suggestions on improvement. Only be able do en passant, castling, loading FEN positions, and also perft as well, and that it complies correctly and runs correctly and using the tests, the code that you've added won't break it as well. Good luck and have fun with it!*

What it did end up spewing out was a copy of the ZIP file that I had gave ChatGPT, and added on the new methods
and tests that came with this assignment. In the end, after compiling it here on VSCode, all the tests and the previous
tests from the previous assignments and milestones also still worked in the end.

**The first red:** Again, I didn't use a coding agent, but I did use ChatGPT for brainstorming. What I asked
was for ideas or starting points when I got stuck like "How am I able to call this reference to make this work?"
in a broad manner. I also used it for debugging as well, when the graphical view wasn't working what
I expected it do

**A bug perft found:** This is interesting because the run was that Perft.java was working perfectly fine, so I decided to break
its code on purpose to make up a bug that was considered. The "break" that I decided to make is this one here:

if (move.moved().type() == PieceType.PAWN && Math.abs(move.to().rank() - move.from().rank()) == 1)
{enPassantTarget = new Position(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
}

Here, the little break is when I changed move.to.rank() - move.from().rank() == 2 to == 1.
It's a very small change, but this make that it breaks the En Passant Rule in that instead of the pawn
moving its first move two spaces forward, it's actually one space forward. A very small change, but it does
decrease the number of Perft moves. For the third depth, it decreases from 2812 to 2810, the second depth
from 43,238 to 43,102, and so on.

**Review:** Here are three different things that ChatGPT added that is considered to be pretty important here.

The first one is Fen.java, which the .java program that is able to load the FEN position. It first actually checks
whether or not the FEN position is actually legal and actually a FEN position to load in the first place. If not, then
it throws an illegalArgumentException that this is an illegal FEN position. Once the position is legal, then it
basically parses the FEN position and then loads it into the game for it to play and analyze.

The second one is of course Perft.java, which creates the depth of the amount of moves created. This is a recursion method, as
it's a very short yet effective method. What it does it that it just creates a copy of the legal moves of the game parameter that
is being taken in, and that every time it makes said legal move, it then recurses into it using the method count. The count method, what
it does it basically creates an iterator and whenever edge cases such as negative perft counts of the game being null, it will throw an
exception. In any other case, it adds one to the perft count, and then undos the move for the next one to continue.

The third and final one is pretty interesting, and I think this is where I also decided to keep it here. There is a mini record in 
Game.java now called RuleState, which has two parameters: an int castlingRights, and Position enPassantTarget. This is an pretty interesting
one, mainly because it's a mini record inside of a class, something that I hadn't been familiar with. What it does is that it
stores basically whether or not a move at that point in the game has castlingRights (where castling is possible) and whether or not
en Passant is possible, where it checks if there is a place where en Passant is possible. Once that is done, it returns a RuleState
object in which it which it gets created as a legal move, which is pretty nice and cool.

**Comparison:** I slightly ran out of time doing this, in which I wasn't able to complete a second run for this one.
I figured that the first one was pretty decent, and that I was fully able to understand what it was doing and what it
was asking, and I was content with that.