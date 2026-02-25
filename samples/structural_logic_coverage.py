"""
Structural Logic Coverage Examples (Section 8.3)
These examples demonstrate applying logic coverage criteria to actual programs.
Based on examples from "Introduction to Software Testing" (2nd Edition), Section 8.3.
"""


class Thermostat:
    """
    Thermostat class example from Section 8.3.
    Demonstrates predicates with internal variables and reachability.
    """
    
    def __init__(self):
        self.cur_temp = 0
        self.threshold_diff = 5
        self.min_lag = 10
        self.time_since_last_run = 0
        self.override = False
        self.over_temp = 0
        self.programmed_settings = None
        self.period = None
        self.day = None
    
    def set_cur_temp(self, temp):
        self.cur_temp = temp
    
    def set_threshold_diff(self, diff):
        self.threshold_diff = diff
    
    def set_min_lag(self, lag):
        self.min_lag = lag
    
    def set_time_since_last_run(self, time):
        self.time_since_last_run = time
    
    def set_override(self, override):
        self.override = override
    
    def set_over_temp(self, temp):
        self.over_temp = temp
    
    def set_programmed_settings(self, settings):
        self.programmed_settings = settings
    
    def set_period(self, period):
        self.period = period
    
    def set_day(self, day):
        self.day = day
    
    def get_desired_temp(self):
        """Gets desired temperature from programmed settings."""
        if self.programmed_settings and self.period and self.day:
            return self.programmed_settings.get_setting(self.period, self.day)
        return 70  # Default
    
    def turn_heater_on(self, programmed_settings):
        """
        Main method with complex predicate.
        Predicate on lines 28-30: (curTemp < dTemp - thresholdDiff) || 
                                   (Override && (curTemp < overTemp - thresholdDiff)) && 
                                   (timeSinceLastRun > minLag)
        
        Simplified: (a || (b && c)) && d
        where:
        a = curTemp < dTemp - thresholdDiff
        b = Override
        c = curTemp < overTemp - thresholdDiff
        d = timeSinceLastRun > minLag
        """
        self.programmed_settings = programmed_settings
        d_temp = self.get_desired_temp()
        
        # Main predicate: (a || (b && c)) && d
        if ((self.cur_temp < d_temp - self.threshold_diff) or 
            (self.override and (self.cur_temp < self.over_temp - self.threshold_diff))) and \
           (self.time_since_last_run > self.min_lag):
            # Nested predicate on line 34
            if self.cur_temp < d_temp - self.threshold_diff:
                return True
            else:
                return False
        else:
            return False


def check_it(a, b, c):
    """
    Example from Section 8.3 Exercise 5.
    Demonstrates predicate transformation issues.
    """
    if a and b:
        print("S1")
    if a and c:
        print("S2")


def two_pred(x, y, z):
    """
    Example from Section 8.3 Exercise 6.
    Method with two predicates for RACC and RICC testing.
    """
    if x > 0 and y > 0:
        return 1
    if z > 0:
        return 2
    return 0


def side_effect_predicate(a, b_func):
    """
    Example from Section 8.3.5 - Side Effects in Predicates.
    Demonstrates the problem: A && (B || A)
    where B might have side effects that change A.
    
    Note: In Python, this is less common due to evaluation order,
    but demonstrates the concept.
    """
    # Simulating: A && (B || A)
    # If b_func() has side effects that modify a, this becomes complex
    if a and (b_func() or a):
        return True
    return False


def predicate_transformation_example(a, b, c):
    """
    Example from Section 8.3.4 - Predicate Transformation Issues.
    Original: if (a && b) || (a && c): S1 else: S2
    
    This demonstrates why transforming predicates to eliminate
    multi-clause predicates is not recommended.
    """
    if (a and b) or (a and c):
        print("S1")
    else:
        print("S2")


def complex_nested_predicates(x, y, z, w):
    """
    More complex example with nested predicates and reachability issues.
    Demonstrates predicates at different nesting levels.
    """
    if x > 0:
        if y > 0:
            if z > 0 and w > 0:
                return 1
            return 2
        return 3
    return 4


class ProgrammedSettings:
    """Helper class for Thermostat example."""
    
    def __init__(self):
        self.settings = {}
    
    def set_setting(self, period, day, temp):
        self.settings[(period, day)] = temp
    
    def get_setting(self, period, day):
        return self.settings.get((period, day), 70)
