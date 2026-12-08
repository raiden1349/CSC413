## 1. Castling Rights ##

**Context.** I gave ChatGPT full control of the program, other than the fact to not touch
the other previous methods that I have made, just to add onto the program.

**Options.** Assuming this considers two runs, I decided to just keep the one and only
that I have, mainly because all of its tests actually ran correctly. This would probably
be the same answer for the rest of these.

**Decision.** I just kept the first run, which is the RuleState record in Game.java

**How We'd Know It's Wrong.** There are three tests for this one in SpecialMovesTest.java:
The first being castleAndUndo, which plays the castling move and then undos, so it checks
if that step is right. The second step is cannotCastleThroughCheck, in which it does not 
create a move when the king is in check, and the last one is captruingHomeRookRemovesRight, in
which if the home rook is captured, then a castling move is not allowed.

## 2. En Passant Check ##

**Context.** I gave ChatGPT full control of the program, other than the fact to not touch
the other previous methods that I have made, just to add onto the program.

**Options.** Assuming this considers two runs, I decided to just keep the one and only
that I have, mainly because all of its tests actually ran correctly. This would probably
be the same answer for the rest of these.

**Decision.** I just kept the first run, which is the RuleState record in Game.java, in which
it is extended in Pawn.java

**How We'd Know It's Wrong.** There are two tests here: The first one is enPassantAnd Undo, which
plays the en Passant move and then undos and sees if it's done correctly, and the second one, which
is enPassantExpires, which is when if the player makes a different move where En Passant is possible,
then the en Passant Move is gone and removed.

## 1. Castling and En Passant as Moves ##

**Context.** I gave ChatGPT full control of the program, other than the fact to not touch
the other previous methods that I have made, just to add onto the program.

**Options.** Assuming this considers two runs, I decided to just keep the one and only
that I have, mainly because all of its tests actually ran correctly. This would probably
be the same answer for the rest of these.

**Decision.** I just kept the first run, which is the RuleState record in Game.java

**How We'd Know It's Wrong.** We can just use the undo tests that is given in
SpecialMovesTest, to see whether or not that the program undos the move after playing it.