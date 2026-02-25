"""
Specification-Based Logic Coverage Examples (Section 8.4)
These examples demonstrate applying logic coverage criteria to specifications,
particularly preconditions and postconditions.
Based on examples from "Introduction to Software Testing" (2nd Edition), Section 8.4.
"""


def cal(month1, month2, day1, day2, year):
    """
    Calendar method example from Section 8.4.
    
    Preconditions (all must be true):
    1. month1 >= 1
    2. month1 <= 12
    3. month2 >= 1
    4. month2 <= 12
    5. day1 >= 1
    6. day1 <= 31
    7. day2 >= 1
    8. day2 <= 31
    9. year >= 1
    10. year <= 10000
    11. month1 <= month2
    
    Predicate: (month1 >= 1) && (month1 <= 12) && (month2 >= 1) && 
               (month2 <= 12) && (day1 >= 1) && (day1 <= 31) && 
               (day2 >= 1) && (day2 <= 31) && (year >= 1) && 
               (year <= 10000) && (month1 <= month2)
    
    This is a DNF predicate (all ANDs, no ORs) with 11 clauses.
    """
    # Check preconditions
    if not (month1 >= 1 and month1 <= 12 and
            month2 >= 1 and month2 <= 12 and
            day1 >= 1 and day1 <= 31 and
            day2 >= 1 and day2 <= 31 and
            year >= 1 and year <= 10000 and
            month1 <= month2):
        raise ValueError("Invalid input parameters")
    
    # Calculate days between two dates
    # Simplified implementation
    days_in_month = [31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31]
    
    # Check for leap year
    if (year % 4 == 0 and year % 100 != 0) or (year % 400 == 0):
        days_in_month[1] = 29
    
    if month1 == month2:
        return abs(day2 - day1)
    
    total_days = 0
    # Days remaining in month1
    total_days += days_in_month[month1 - 1] - day1
    
    # Days in months between
    for m in range(month1 + 1, month2):
        total_days += days_in_month[m - 1]
    
    # Days in month2
    total_days += day2
    
    return total_days


class Stack:
    """
    Stack example with preconditions.
    Demonstrates specification-based logic coverage for data structures.
    """
    
    def __init__(self, max_size=100):
        self.items = []
        self.max_size = max_size
    
    def push(self, item):
        """
        Precondition: not stackFull() && item is not None
        
        Predicate: !stackFull() && item is not None
        """
        if len(self.items) >= self.max_size:
            raise ValueError("Stack is full")
        if item is None:
            raise ValueError("Cannot push None")
        self.items.append(item)
    
    def pop(self):
        """
        Precondition: not stackEmpty()
        
        Predicate: !stackEmpty()
        """
        if len(self.items) == 0:
            raise ValueError("Stack is empty")
        return self.items.pop()
    
    def peek(self):
        """
        Precondition: not stackEmpty()
        
        Predicate: !stackEmpty()
        """
        if len(self.items) == 0:
            raise ValueError("Stack is empty")
        return self.items[-1]
    
    def is_empty(self):
        return len(self.items) == 0
    
    def is_full(self):
        return len(self.items) >= self.max_size


def validate_user_input(username, password, email, age):
    """
    Example with multiple preconditions connected by AND.
    
    Preconditions:
    1. username is not None and not empty
    2. password length >= 8
    3. email contains '@'
    4. age >= 18
    
    Predicate: (username is not None and username != "") && 
               (len(password) >= 8) && 
               ('@' in email) && 
               (age >= 18)
    """
    if not (username and username != "" and
            len(password) >= 8 and
            '@' in email and
            age >= 18):
        raise ValueError("Invalid user input")
    return True


def process_order(item_count, total_price, discount_code, member_status):
    """
    Example with complex precondition involving OR.
    
    Precondition: (item_count > 0 && total_price > 0) || 
                  (discount_code is not None && member_status == "premium")
    
    Predicate: (item_count > 0 && total_price > 0) || 
               (discount_code is not None && member_status == "premium")
    """
    if not ((item_count > 0 and total_price > 0) or
            (discount_code is not None and member_status == "premium")):
        raise ValueError("Invalid order parameters")
    
    # Process order logic
    return "Order processed"


def file_operation(filename, mode, buffer_size):
    """
    Example with file operation preconditions.
    
    Preconditions:
    1. filename is not None
    2. filename != ""
    3. mode in ['r', 'w', 'a', 'r+']
    4. buffer_size > 0
    5. buffer_size <= 1024 * 1024  # 1MB max
    
    Predicate: (filename is not None) && 
               (filename != "") && 
               (mode in ['r', 'w', 'a', 'r+']) && 
               (buffer_size > 0) && 
               (buffer_size <= 1048576)
    """
    valid_modes = ['r', 'w', 'a', 'r+']
    
    if not (filename is not None and
            filename != "" and
            mode in valid_modes and
            buffer_size > 0 and
            buffer_size <= 1024 * 1024):
        raise ValueError("Invalid file operation parameters")
    
    # File operation logic
    return f"File {filename} opened in mode {mode}"


def database_query(table_name, columns, where_clause, limit):
    """
    Example with database query preconditions.
    
    Preconditions:
    1. table_name is not None
    2. table_name != ""
    3. columns is not None
    4. len(columns) > 0
    5. where_clause is None or (where_clause is not None and where_clause != "")
    6. limit is None or (limit is not None and limit > 0)
    
    Predicate: (table_name is not None) && 
               (table_name != "") && 
               (columns is not None) && 
               (len(columns) > 0) && 
               (where_clause is None or (where_clause is not None and where_clause != "")) &&
               (limit is None or (limit is not None and limit > 0))
    """
    if not (table_name is not None and
            table_name != "" and
            columns is not None and
            len(columns) > 0 and
            (where_clause is None or (where_clause is not None and where_clause != "")) and
            (limit is None or (limit is not None and limit > 0))):
        raise ValueError("Invalid query parameters")
    
    # Query logic
    return f"SELECT {', '.join(columns)} FROM {table_name}"


def api_request(endpoint, method, headers, body):
    """
    Example with API request preconditions.
    
    Preconditions:
    1. endpoint is not None
    2. endpoint.startswith('/')
    3. method in ['GET', 'POST', 'PUT', 'DELETE']
    4. headers is not None
    5. (method == 'GET' and body is None) or (method != 'GET' and body is not None)
    
    Predicate: (endpoint is not None) && 
               (endpoint.startswith('/')) && 
               (method in ['GET', 'POST', 'PUT', 'DELETE']) && 
               (headers is not None) && 
               ((method == 'GET' and body is None) or (method != 'GET' and body is not None))
    """
    valid_methods = ['GET', 'POST', 'PUT', 'DELETE']
    
    if not (endpoint is not None and
            endpoint.startswith('/') and
            method in valid_methods and
            headers is not None and
            ((method == 'GET' and body is None) or (method != 'GET' and body is not None))):
        raise ValueError("Invalid API request parameters")
    
    # API request logic
    return f"{method} {endpoint}"
