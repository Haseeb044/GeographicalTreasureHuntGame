/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dsa_game_project;

import java.util.HashMap;

public class ClueTrie {
    private TrieNode root;
    
    public ClueTrie() {
        root = new TrieNode();
    }
    
    public void insert(String keyword, String clue) {
        TrieNode current = root;
        
        for (char c : keyword.toCharArray()) {
            current.children.putIfAbsent(c, new TrieNode());
            current = current.children.get(c);
        }
        
        current.isEndOfWord = true;
        current.clue = clue;
    }
    
    public String search(String keyword) {
        TrieNode current = root;
        
        for (char c : keyword.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return null;
            }
            current = current.children.get(c);
        }
        
        return current.isEndOfWord ? current.clue : null;
    }
    
    public boolean startsWith(String prefix) {
        TrieNode current = root;
        
        for (char c : prefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                return false;
            }
            current = current.children.get(c);
        }
        
        return true;
    }
    
    // Inner class for Trie nodes
    private static class TrieNode {
        HashMap<Character, TrieNode> children;
        boolean isEndOfWord;
        String clue;
        
        public TrieNode() {
            children = new HashMap<>();
            isEndOfWord = false;
            clue = null;
        }
    }
}
