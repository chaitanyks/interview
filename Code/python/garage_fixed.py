"""The repaired version of garage.py. Try it yourself first."""


class Garage:
    """Cars to rent. Days are numbers. The last day of a booking is not included."""
    def __init__(self, cars=None):
        self.cars = [] if cars is None else cars     # a new list for each garage

    def add(self, car_id):
        self.cars.append({"id": car_id, "price": 50, "bookings": []})

    def free(self, start, end):
        return [car for car in self.cars
                if all(end <= s or start >= e for s, e in car["bookings"])]

    def rent(self, car_id, start, end):
        for car in self.free(start, end):
            if car["id"] == car_id:
                car["bookings"].append((start, end))         # the car itself, not a copy
                return True
        return False

    def edit(self, car_id, changes):
        for car in self.cars:
            if car["id"] == car_id:
                car.update(changes)
                return car
        return None
