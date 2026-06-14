/**
 * 建木表达式语言（JianMu EL）语法定义文件。
 * <p>
 * 基于 ANTLR4 语法定义，描述了建木表达式语言的完整词法和语法规则。
 * 支持的字面量：整数、浮点数、字符串、布尔值、null。
 * 支持的运算：算术运算（+、-、*、/、%）、关系比较（>、>=、<、<=、==、!=）、
 * 逻辑运算（&&、||、!）、字符串拼接（+）、隐式类型转换、变量引用（${...}）、模板字符串（`...`）。
 * </p>
 * <p>
 * 运算符优先级（从高到低）：
 * <ol>
 *   <li>一元前缀运算：!</li>
 *   <li>乘除取模：*、/、%</li>
 *   <li>加减：+、-</li>
 *   <li>大小比较：>、>=、<、<=</li>
 *   <li>等值比较：==、!=</li>
 *   <li>逻辑与：&&</li>
 *   <li>逻辑或：||</li>
 * </ol>
 * </p>
 */
grammar JianMuEl;

// 指定生成的 Java 类所属的包名
@header {
package dev.jianmu.el.antlr4;
}

// 顶层规则：一个完整的等式由表达式和文件结束符组成
equation : expression EOF;

// 字面量规则：支持整数、浮点数、字符串、布尔值和null五种基本字面量
literal
    : INT_LITERAL      // 整数字面量，如 123
    | FLOAT_LITERAL    // 浮点数字面量，如 3.14
    | STRING_LITERAL   // 字符串字面量，双引号包裹，如 "hello"
    | BOOL_LITERAL     // 布尔字面量，true 或 false
    | NULL_LITERAL     // null字面量
    ;

// 表达式规则：定义了各种运算的优先级和结合性
expression
    : primary                                                    // 基本表达式单元
    | prefix=NOT expression                                      // 前缀非运算，如 !true
    | expression bop=(TIMES|DIV|MODULO) expression               // 乘法、除法、取模运算
    | expression bop=(PLUS|MINUS) expression                     // 加法、减法运算
    | expression bop=(LE | GE | GT | LT) expression              // 大小比较运算（<=、>=、>、<）
    | expression bop=(EQ | NE) expression                        // 等值比较运算（==、!=）
    | expression bop=AND expression                              // 逻辑与运算（&&）
    | expression bop=OR expression                               // 逻辑或运算（||）
    ;

// 基本表达式规则：字面量、括号分组、变量引用、模板字符串
primary
    : '(' expression ')'    // 括号分组子表达式，改变运算优先级
    | literal               // 字面量
    | VARNAME               // 变量引用，格式为 ${变量名}
    | TEMPLATE              // 模板字符串，反引号包裹，支持内嵌变量，如 `hello ${name}`
    ;

// ==================== 字面量词法规则 ====================

// 整数字面量：一个或多个数字组成
INT_LITERAL: DIGIT+;
// 浮点数字面量：数字 + 小数点 + 可选的小数部分
FLOAT_LITERAL: DIGIT+ '.' DIGIT*;
// 布尔字面量：true 或 false 关键字
BOOL_LITERAL:       'true'
            |       'false'
            ;
// 字符串字面量：双引号包裹，支持转义序列，不允许跨行
STRING_LITERAL:     '"' (~["\\\r\n] | EscapeSequence)* '"';
// null字面量：null 关键字，表示空值
NULL_LITERAL:       'null';
// 模板字符串字面量：反引号包裹，支持内嵌变量和多行文本
TEMPLATE:           '`' (~[\\\r] | EscapeSequence)* '`';

// ==================== 运算符词法规则 ====================

LBRACK :  '[';      // 左方括号
RBRACK :  ']';      // 右方括号
LPAREN :  '(';      // 左圆括号
RPAREN :  ')';      // 右圆括号
PLUS   :  '+';      // 加号（算术加法 / 字符串拼接）
MINUS  :  '-';      // 减号
TIMES  :  '*';      // 乘号
DIV    :  '/';      // 除号
MODULO :  '%';      // 取模号

DOT    :  '.';      // 点号（用于变量作用域分隔，如 node.output）

GT     :  '>';      // 大于
GE     :  '>=';     // 大于等于
LT     :  '<';      // 小于
LE     :  '<=';     // 小于等于

EQ     :  '==';     // 等于
NE     :  '!=';     // 不等于

NOT    :  '!';      // 逻辑非（前缀运算符）
AND    :  '&&';     // 逻辑与
OR     :  '||';     // 逻辑或

// ==================== 变量引用相关词法规则 ====================

DollarString : '$';               // 美元符号，变量引用前缀的一部分
OpenCurlyBracket:   '{';          // 左花括号，变量引用前缀的一部分
CloseCurlyBracket:  '}';         // 右花括号，变量引用后缀
REVERSE_QUOTE_SYMB: '`';         // 反引号，模板字符串定界符

// 空白字符跳过规则：空格、制表符、回车、换行均被忽略
WS  : [ \t\r\n]+ -> skip ;

// 变量名规则：格式为 ${字母开头的标识符}，标识符可包含字母、数字和点号
// 例如：${name}、${node.output}、${a1.b2}
VARNAME: DollarString OpenCurlyBracket Letter LetterOrDigitOrDot* CloseCurlyBracket;

// ==================== 片段规则（Fragment，仅供其他词法规则复用，不会生成词法符号） ====================

// 转义序列片段：支持常见转义字符和 Unicode 转义
fragment EscapeSequence
    : '\\' [btnfr"'\\]                          // 单字符转义：\b \t \n \f \r \" \' \\
    | '\\' ([0-3]? [0-7])? [0-7]               // 八进制转义
    | '\\' 'u'+ HexDigit HexDigit HexDigit HexDigit  // Unicode转义，如 \u0041
    ;
// 十六进制数字片段
fragment HexDigit
    : [0-9a-fA-F]
    ;
// 十进制数字片段
fragment DIGIT
   : [0-9]
   ;
// 字母、数字和点号片段：用于变量名中标识符的组成
fragment LetterOrDigitOrDot
    : Letter
    | DOT
    | [0-9]
    ;
// 字母片段：支持 ASCII 字母、美元符号、下划线，以及 Unicode 字母（含 UTF-16 代理对）
fragment Letter
    : [a-zA-Z$_]                                      // ASCII 字母、美元符号、下划线
    | ~[\u0000-\u007F\uD800-\uDBFF]                    // 非 ASCII 且非代理项的 Unicode 字符
    | [\uD800-\uDBFF] [\uDC00-\uDFFF]                  // UTF-16 代理对，覆盖 U+10000 到 U+10FFFF
    ;