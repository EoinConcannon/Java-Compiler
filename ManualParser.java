import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ManualParser {
	public static void main(String[] args) {
		System.out.println("My Lang");

		Scanner sc = new Scanner(System.in);
		ManualParser mp = new ManualParser();

		Map<String, String> variables = new HashMap<>();

		while (true) {
			System.out.print(">");
			String userInput = sc.nextLine();

			// User hits enter
			if (userInput.isEmpty()) {
				continue;
			}

			// Handle strings before tokenising
			String stringVar = null;
			if (userInput.contains("\"")) {
				int firstQuote = userInput.indexOf("\"");
				int lastQuote = userInput.lastIndexOf("\"");
				if (firstQuote != lastQuote && firstQuote != -1) {
					stringVar = userInput.substring(firstQuote + 1, lastQuote);
					// Replace the string literal with a placeholder
					userInput = userInput.substring(0, firstQuote) + "STRING_LITERAL"
							+ userInput.substring(lastQuote + 1);
				}
			}

			userInput = userInput.replace(";", " ;");
			userInput = userInput.replaceFirst("#", "# ");

			String[] inputTokens = userInput.split(" ");

			// # represents a comment
			if (inputTokens[0].equals("#")) {
				continue;
			}

			// Check if ; is at the end
			if (!inputTokens[(inputTokens.length - 1)].equals(";")) {
				throw new IllegalArgumentException("Syntax Error: Missing semicolon");
			}

			if (mp.keywordHandler(inputTokens[0])) { // Check for let / print / upper / lower / len / concat / reverse
				if (inputTokens[0].equals("let")) {
					if (Character.isDigit(inputTokens[1].charAt(0)) || inputTokens[1].contains("-")) {
						throw new IllegalArgumentException("Syntax Error: Invalid variable name");
					} else if (variables.containsKey(inputTokens[1])) {
						throw new IllegalArgumentException("Variable name already exists");
					} else {
						if (!inputTokens[2].equals("=")) {
							throw new IllegalArgumentException("Syntax Error: Expected '='");
						} else {
							if (inputTokens[3].equals(";")) {
								throw new IllegalArgumentException("Syntax Error: Missing value");
							} else if (inputTokens[3].equals("STRING_LITERAL")) {
								// Assign string literal to variable
								variables.put(inputTokens[1], stringVar);
							} else if (inputTokens[3].equals("concat")) {
								// let result = concat x y;
								if (inputTokens.length < 6) {
									throw new IllegalArgumentException("Syntax Error: concat requires two arguments");
								}
								String arg1 = variables.containsKey(inputTokens[4]) ? variables.get(inputTokens[4])
										: inputTokens[4];
								String arg2 = variables.containsKey(inputTokens[5]) ? variables.get(inputTokens[5])
										: inputTokens[5];
								variables.put(inputTokens[1], arg1 + arg2);
							} else if (inputTokens[3].equals("len")) {
								// let x = len "hello";
								if (inputTokens.length < 5) {
									throw new IllegalArgumentException("Syntax Error: len requires one argument");
								}
								String arg;
								if (inputTokens[4].equals("STRING_LITERAL")) {
									arg = stringVar;
								} else if (variables.containsKey(inputTokens[4])) {
									arg = variables.get(inputTokens[4]);
								} else {
									arg = inputTokens[4];
								}
								variables.put(inputTokens[1], String.valueOf(arg.length()));
							} else if (inputTokens[3].equals("reverse")) {
								// let x = reverse "hello";
								if (inputTokens.length < 5) {
									throw new IllegalArgumentException("Syntax Error: reverse requires one argument");
								}
								String arg;
								if (inputTokens[4].equals("STRING_LITERAL")) {
									arg = stringVar;
								} else if (variables.containsKey(inputTokens[4])) {
									arg = variables.get(inputTokens[4]);
								} else {
									arg = inputTokens[4];
								}
								variables.put(inputTokens[1], new StringBuilder(arg).reverse().toString());
							} else if (inputTokens.length > 5) { // If statement is longer than "let x = 1;"
								if (mp.operatorChecker(inputTokens[4])) {
									if (variables.containsKey(inputTokens[5])) {
										variables.put(inputTokens[1], mp.calculateNumber(inputTokens[3], inputTokens[4],
												variables.get(inputTokens[5])));
									} else if (inputTokens[5].matches(".*\\d.*")) {
										variables.put(inputTokens[1],
												mp.calculateNumber(inputTokens[3], inputTokens[4], inputTokens[5]));
									} else {
										throw new IllegalArgumentException("Syntax Error");
									}
								} else {
									throw new IllegalArgumentException("Syntax Error");
								}
							} else if (variables.containsKey(inputTokens[3])) {
								variables.put(inputTokens[1], variables.get(inputTokens[3]));
							} else {
								variables.put(inputTokens[1], inputTokens[3]);
							}
						}
					}
				} else if (inputTokens[0].equals("print")) {
					if (inputTokens[1].equals(";")) {
						throw new IllegalArgumentException("Syntax Error: Nothing to print");
					} else if (inputTokens[1].equals("STRING_LITERAL")) {
						// Print string literal directly
						System.out.println(stringVar);
					} else {
						if (variables.containsKey(inputTokens[1])) {
							String varValue = variables.get(inputTokens[1]);

							// Check if it's a numeric variable or string variable
							if (!varValue.matches(".*\\d.*")) {
								// It's a string variable, just print it
								System.out.println(varValue);
							} else if (inputTokens.length == 3) { // ordinary print statement
								System.out.println(varValue);
							} else {
								if (mp.isIncrDecrOperator(inputTokens[2])) {
									System.out.println(mp.calculateIncrDecr(varValue, inputTokens[2]));
								} else if (mp.operatorChecker(inputTokens[2])) {
									if (variables.containsKey(inputTokens[3])) {
										System.out.println(mp.calculateNumber(varValue, inputTokens[2],
												variables.get(inputTokens[3])));
									} else if (inputTokens[3].matches(".*\\d.*")) {
										System.out
												.println(mp.calculateNumber(varValue, inputTokens[2], inputTokens[3]));
									}
								} else {
									throw new IllegalArgumentException("Syntax Error");
								}
							}
						} else if (inputTokens[1].matches(".*\\d.*")) {
							if (inputTokens.length == 3) {
								System.out.println(inputTokens[1]);
							} else {
								if (mp.operatorChecker(inputTokens[2])) {
									if (mp.isIncrDecrOperator(inputTokens[2])) {
										System.out.println(mp.calculateIncrDecr(inputTokens[1], inputTokens[2]));
									} else if (variables.containsKey(inputTokens[3])) {
										System.out.println(mp.calculateNumber(inputTokens[1], inputTokens[2],
												variables.get(inputTokens[3])));
									} else if (inputTokens[3].matches(".*\\d.*")) {
										System.out.println(
												mp.calculateNumber(inputTokens[1], inputTokens[2], inputTokens[3]));
									}
								} else {
									throw new IllegalArgumentException("Syntax Error");
								}
							}
						} else {
							throw new IllegalArgumentException("Syntax Error: Unknown variable or invalid expression");
						}
					}
				} else if (inputTokens[0].equals("upper")) {
					// upper "hello"; or upper x;
					if (inputTokens[1].equals(";")) {
						throw new IllegalArgumentException("Syntax Error: Nothing to uppercase");
					} else if (inputTokens[1].equals("STRING_LITERAL")) {
						// Convert string literal to uppercase
						System.out.println(stringVar.toUpperCase());
					} else if (variables.containsKey(inputTokens[1])) {
						String varValue = variables.get(inputTokens[1]);
						// Check if it's a string (not numeric)
						if (varValue.matches(".*\\d.*")) {
							throw new IllegalArgumentException("Cannot uppercase numeric variable");
						}
						System.out.println(varValue.toUpperCase());
					} else {
						throw new IllegalArgumentException("Syntax Error: Unknown variable");
					}
				} else if (inputTokens[0].equals("lower")) {
					// lower "HELLO"; or lower x;
					if (inputTokens[1].equals(";")) {
						throw new IllegalArgumentException("Syntax Error: Nothing to lowercase");
					} else if (inputTokens[1].equals("STRING_LITERAL")) {
						// Convert string literal to lowercase
						System.out.println(stringVar.toLowerCase());
					} else if (variables.containsKey(inputTokens[1])) {
						String varValue = variables.get(inputTokens[1]);
						// Check if it's a string (not numeric)
						if (varValue.matches(".*\\d.*")) {
							throw new IllegalArgumentException("Cannot lowercase numeric variable");
						}
						System.out.println(varValue.toLowerCase());
					} else {
						throw new IllegalArgumentException("Syntax Error: Unknown variable");
					}
				} else if (inputTokens[0].equals("len")) {
					// len "hello"; or len x;
					if (inputTokens[1].equals(";")) {
						throw new IllegalArgumentException("Syntax Error: Nothing to measure length");
					} else if (inputTokens[1].equals("STRING_LITERAL")) {
						// Print length of string literal
						System.out.println(stringVar.length());
					} else if (variables.containsKey(inputTokens[1])) {
						String varValue = variables.get(inputTokens[1]);
						// Can work on any string (including numeric strings)
						System.out.println(varValue.length());
					} else {
						throw new IllegalArgumentException("Syntax Error: Unknown variable");
					}
				} else if (inputTokens[0].equals("concat")) {
					// concat "hello" "world"; or concat x y;
					if (inputTokens.length < 4) {
						throw new IllegalArgumentException("Syntax Error: concat requires two arguments");
					}

					String arg1, arg2;

					// Handle first argument
					if (inputTokens[1].equals("STRING_LITERAL")) {
						arg1 = stringVar;
						String remainingInput = userInput;
						int firstQ = remainingInput.indexOf("\"");
						remainingInput = remainingInput.substring(firstQ + 1);
						int secondQ = remainingInput.indexOf("\"");
						remainingInput = remainingInput.substring(secondQ + 1);
						int thirdQ = remainingInput.indexOf("\"");
						int fourthQ = remainingInput.lastIndexOf("\"");
						if (thirdQ != -1 && fourthQ != -1 && thirdQ != fourthQ) {
							arg2 = remainingInput.substring(thirdQ + 1, fourthQ);
						} else if (variables.containsKey(inputTokens[2])) {
							arg2 = variables.get(inputTokens[2]);
						} else {
							arg2 = inputTokens[2];
						}
					} else if (variables.containsKey(inputTokens[1])) {
						arg1 = variables.get(inputTokens[1]);
						// Handle second argument
						if (inputTokens[2].equals("STRING_LITERAL")) {
							arg2 = stringVar;
						} else if (variables.containsKey(inputTokens[2])) {
							arg2 = variables.get(inputTokens[2]);
						} else {
							arg2 = inputTokens[2];
						}
					} else {
						arg1 = inputTokens[1];
						// Handle second argument
						if (inputTokens[2].equals("STRING_LITERAL")) {
							arg2 = stringVar;
						} else if (variables.containsKey(inputTokens[2])) {
							arg2 = variables.get(inputTokens[2]);
						} else {
							arg2 = inputTokens[2];
						}
					}

					System.out.println(arg1 + arg2);
				} else if (inputTokens[0].equals("reverse")) {
					// reverse "hello"; or reverse x;
					if (inputTokens[1].equals(";")) {
						throw new IllegalArgumentException("Syntax Error: Nothing to reverse");
					} else if (inputTokens[1].equals("STRING_LITERAL")) {
						// Reverse string literal
						System.out.println(new StringBuilder(stringVar).reverse().toString());
					} else if (variables.containsKey(inputTokens[1])) {
						String varValue = variables.get(inputTokens[1]);
						System.out.println(new StringBuilder(varValue).reverse().toString());
					} else {
						throw new IllegalArgumentException("Syntax Error: Unknown variable");
					}
				} else {
					throw new IllegalArgumentException("Unknown Variable");
				}
			} else if (variables.containsKey(inputTokens[0])) {
				// Check if it's a string variable
				String varValue = variables.get(inputTokens[0]);
				if (!varValue.matches(".*\\d.*")) {
					throw new IllegalArgumentException("Cannot perform operations on string variable");
				}

				if (mp.isIncrDecrOperator(inputTokens[1])) {
					variables.put(inputTokens[0], mp.calculateIncrDecr(varValue, inputTokens[1]));
				} else {
					throw new IllegalArgumentException("Unknown Variable");
				}
			} else {
				throw new IllegalArgumentException("Unknown keyword: " + inputTokens[0]);
			}
		}
	}

	public boolean operatorChecker(String operator) {
		switch (operator) {
		case "+":
		case "-":
		case "*":
		case "/":
			return true;
		default:
			return false;
		}
	}

	public boolean isIncrDecrOperator(String operator) {
		switch (operator) {
		case "++":
		case "--":
			return true;
		default:
			return false;
		}
	}

	public String calculateNumber(String var1, String operator, String var2) {
		if (var1.matches(".*\\d.*") && var2.matches(".*\\d.*")) {
			// Using doubles for consistent decimal handling
			double num1 = Double.parseDouble(var1);
			double num2 = Double.parseDouble(var2);
			double result = 0;

			switch (operator) {
			case "+":
				result = num1 + num2;
				break;
			case "-":
				result = num1 - num2;
				break;
			case "*":
				result = num1 * num2;
				break;
			case "/":
				result = num1 / num2;
				break;
			}

			// Return as integer string if it's a whole number, otherwise return as decimal
			if (result == Math.floor(result) && !Double.isInfinite(result)) {
				return String.valueOf((int) result);
			} else {
				return String.valueOf(result);
			}
		} else {
			throw new IllegalArgumentException("Syntax Error: Cannot perform arithmetic on non-numeric values");
		}
	}

	public String calculateIncrDecr(String var, String operator) {
		if (var.matches(".*\\d.*")) {
			double num = Double.parseDouble(var);
			double result = 0;

			switch (operator) {
			case "++":
				result = num + 1;
				break;
			case "--":
				result = num - 1;
				break;
			}

			// Return as integer string if it's a whole number
			if (result == Math.floor(result)) {
				return String.valueOf((int) result);
			} else {
				return String.valueOf(result);
			}
		} else {
			throw new IllegalArgumentException("Syntax Error: Cannot increment/decrement non-numeric value");
		}
	}

	public boolean keywordHandler(String keyword) {
		if (keyword.equals("let") || keyword.equals("print") || keyword.equals("upper") || keyword.equals("lower")
				|| keyword.equals("len") || keyword.equals("concat") || keyword.equals("reverse")) {
			return true;
		} else {
			return false;
		}
	}
}