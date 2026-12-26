from garage import Garage


def test_new_garage_is_empty():
    assert Garage().cars == []

def test_a_booked_car_is_not_free():
    g = Garage()
    g.add("a")
    assert g.rent("a", 1, 5)
    assert not g.rent("a", 2, 3)

def test_next_customer_can_start_on_the_last_day():
    g = Garage([{"id": "a", "price": 50, "bookings": [(1, 5)]}])
    assert g.rent("a", 5, 8)

def test_edit_is_saved():
    g = Garage()
    g.add("a")
    g.edit("a", {"price": 80})
    assert g.cars[0]["price"] == 80
