"""AI guide, section 4.4: this class is broken on purpose.

Run: python -m pytest test_garage.py. One of four tests passes. Repair it, and then find the bug that no test shows.
The solution is in garage_fixed.py.
"""


class Garage:
    """Cars to rent. Days are numbers. The last day of a booking is not included."""
    def __init__(self, cars=[]):
        self.cars = cars

    def add(self, car_id):
        self.cars.append({"id": car_id, "price": 50, "bookings": []})

    def free(self, start, end):
        return [car for car in self.cars
                if all(end < s or start > e for s, e in car["bookings"])]

    def rent(self, car_id, start, end):
        for car in self.free(start, end):
            if car["id"] == car_id:
                car = dict(car)
                car["bookings"] = car["bookings"] + [(start, end)]
                return True
        return False

    def edit(self, car_id, changes):
        for car in self.cars:
            if car["id"] == car_id:
                car = {**car, **changes}
                return car
        return None
