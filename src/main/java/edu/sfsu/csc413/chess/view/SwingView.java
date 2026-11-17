package edu.sfsu.csc413.chess.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;


public class SwingView implements BoardView{

    private Game game;

    private JFrame frame;


    private JPanel mainPanel;
    private JPanel boardPanel;
    private JPanel infoPanel;

    private JButton[][]squares = new JButton[8][8];
    private Position selectedSquarePosition = null;
    private List<Move> selectedSquareMoves;

    private JLabel progressLabel;
    private JLabel messageLabel;
    private JButton undoButton;

    private final Border whiteBorder = BorderFactory.createLineBorder(Color.WHITE, 1);
    private final Border colorBorder = BorderFactory.createLineBorder(new Color(189,134,79), 1);

    private final PieceGlyphs glyphs = PieceGlyphs.FIGURES;

    private GameController swingController;

    //Constructor that creates initializes the view of the Chess Board.

    private void initializeFrame(Game game){
        this.game = game;
        frame = new JFrame();
        frame.setTitle("CSC413: Chess Engine");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 800);
        frame.getContentPane().setBackground(Color.gray);
        initializeButtons(game);
    }

    private void initializeButtons(Game game){

        for (int i = 0; i<squares.length;i++){
            for (int j =0;  j<squares[i].length; j++){
                Position position = positionForSquare(i,j);
                squares[i][j] = new JButton();
                if (i % 2 == 1){
                    if (j % 2 == 1){
                        squares[i][j].setBackground(Color.WHITE);
                        squares[i][j].setBorder(whiteBorder);
                        squares[i][j].setText(glyphs.glyphFor(game.board().pieceAt(position)));
                        squares[i][j].addActionListener(event -> { handleSquareClick(position);});
                    }
                    else{
                        squares[i][j].setBackground(new Color(189, 134, 79));
                        squares[i][j].setBorder(colorBorder);
                        squares[i][j].setText(glyphs.glyphFor(game.board().pieceAt(position)));    
                        squares[i][j].addActionListener(event -> { handleSquareClick(position);});           
                    }
                }
                else{
                    if (j % 2 == 0){
                        squares[i][j].setBackground(Color.WHITE);
                        squares[i][j].setBorder(whiteBorder);
                        squares[i][j].setText(glyphs.glyphFor(game.board().pieceAt(position)));
                        squares[i][j].addActionListener(event -> { handleSquareClick(position);});

                    }
                    else{
                        squares[i][j].setBackground(new Color(189, 134, 79));
                        squares[i][j].setBorder(colorBorder);
                        squares[i][j].setText(glyphs.glyphFor(game.board().pieceAt(position)));
                        squares[i][j].addActionListener(event -> { handleSquareClick(position);});
                    }
                }
                
            }
        }
        initializeBoard();
    }

    private void initializeBoard(){
        boardPanel = new JPanel();
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(8,8));

        for (int i = 0; i<squares.length; i++){
            for (int j= 0; j < squares[i].length; j++){
                buttonPanel.add(squares[i][j]);
        }
        }
        buttonPanel.setPreferredSize(new Dimension(650, 650));
        boardPanel.add(buttonPanel);
        initializeMessages();


        
    }

    private void initializeMessages(){

        infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(1,3));

        progressLabel = new JLabel("If this appears, something is wrong.", SwingConstants.CENTER);

        messageLabel = new JLabel("If this appears, something is wrong.", SwingConstants.CENTER);

        undoButton = new JButton("Undo");
        undoButton.addActionListener(event -> { swingController.handle(new PlayerAction.Undo());});

        infoPanel.add(progressLabel);
        infoPanel.add(messageLabel);
        infoPanel.add(undoButton);
        /*frame.add(progressLabel);
        frame.add(messageLabel);
        frame.add(undoLabel);*/

    }


    @Override 
    public void start(GameController controller){
        this.swingController = controller;
        
        mainPanel = new JPanel(new BorderLayout());
        initializeFrame(swingController.game());
        showProgress("Welcome to Chess! Let's Begin!");
        mainPanel.add(boardPanel, BorderLayout.CENTER);
        mainPanel.add(infoPanel, BorderLayout.SOUTH);
        frame.add(mainPanel);
        frame.pack();
        frame.setVisible(true);
        render(swingController.game());
        
    }

    @Override 
    public void showMessage(String showMessage){
        if (messageLabel !=null){
            messageLabel.setText(showMessage);
        }
        
    }

    public void showProgress(String showProgress){
        if (progressLabel !=null){
            progressLabel.setText(showProgress);
        }
    }

    @Override 
    public void render(Game game) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
            Position position = positionForSquare(row, col);

            if (squares[row][col]!=null){
               squares[row][col].setText(glyphs.glyphFor(game.board().pieceAt(position))); 
            }
            
            }   
        }
        showMessage(game.sideToMove().toString() + " to move.");       
    }

    private void handleSquareClick(Position position){
        if (selectedSquarePosition == null && game.board().pieceAt(position)!= null){
            if (game.board().pieceAt(position).color() == game.sideToMove()){
               selectedSquarePosition = position;
            legalMovesForSelectedPiece(selectedSquarePosition);   
            }
            
        }
        else
        {
              for (Move move: legalMovesForSelectedPieceList(selectedSquarePosition)){
                if (move.to().equals(position)){
                    swingController.handle(new PlayerAction.Move(move.toString()));
                    selectedSquarePosition = null;
                    removeHighlights();
                }
            }  
            
            
        }
        showProgress(game.status().toString());
        
    }

    private List<Move> legalMovesForSelectedPieceList(Position position){
        List<Move> list = new ArrayList<>();
        for (Move move: swingController.game().legalMoves()){
            if (move.from().equals(position)){
                list.add(move);
            }
        }
        return list;
    }

    private void legalMovesForSelectedPiece(Position position){
        for (Move move: swingController.game().legalMoves()){
            if (move.from().equals(position)){

                Position destination = move.to();
                squares[destination.rank()][7- destination.file()].setBackground(Color.BLUE);

            }
        }
    }

    private void removeHighlights(){
        for (int i = 0; i<squares.length;i++){
            for (int j =0;  j<squares[i].length; j++){
                if (i % 2 == 1){
                    if (j % 2 == 1){
                        squares[i][j].setBackground(Color.WHITE);
                        squares[i][j].setBorder(whiteBorder);
                    }
                    else{
                        squares[i][j].setBackground(new Color(189, 134, 79));
                        squares[i][j].setBorder(colorBorder);         
                    }
                }
                else{
                    if (j % 2 == 0){
                        squares[i][j].setBackground(Color.WHITE);
                        squares[i][j].setBorder(whiteBorder);

                    }
                    else{
                        squares[i][j].setBackground(new Color(189, 134, 79));
                        squares[i][j].setBorder(colorBorder);
                    }
                }
                
            }
        }
    }

    private Position positionForSquare(int row, int col){
        return new Position(7-col, row);
    }
}