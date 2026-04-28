import React, { useEffect, useState } from 'react';
import { Accordion, Table, Spinner } from 'react-bootstrap';
import PropTypes from 'prop-types';
import { useNavigate } from 'react-router-dom'; // Step 2: Import useNavigate

const History = () => {
  const [carts, setCarts] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate(); // Step 2: Initialize navigate

  useEffect(() => {
    fetch('http://127.0.0.1:8080/api/purchase')
      .then(res => res.json())
      .then(data => {
        const transformed = data.data.purchaseHistory.map(purchase => ({
          date: new Date(purchase.purchaseDate).toLocaleString(),
          total: `$${purchase.totalCost}`,
          items: purchase.items.map((item, index) => {
            const showCartItem = purchase.show_cart?.[index];
            const isBorrowed = showCartItem?.isBorrowed;
  
            const image = item.imageCover?.startsWith('data:image') 
              ? item.imageCover 
              : 'https://via.placeholder.com/50x75.png?text=No+Image';
  
            return {
              id: item._id, // Step 1: Include the book's ID
              image: image,
              name: item.title,
              author: item.author.name,
              price: showCartItem?.finalPrice 
                ? showCartItem.finalPrice.toFixed(2) 
                : item.price.toFixed(2),
              borrowDays: isBorrowed ? showCartItem?.borrowDays : 'Not Borrowed',
              isborrowed: isBorrowed ? 'Borrowed' : 'Not Borrowed'
            };
          })
        }));
        setCarts(transformed);
        setLoading(false);
      })
      .catch(err => {
        console.error('Error fetching history:', err);
        setLoading(false);
      });
  }, []);
  

  if (loading) {
    return <div className="text-center my-5"><Spinner animation="border" /></div>;
  }

  return (
    <div className="cart-checkout-page">
      <div className="container my-5">
        <div className="history-section">
          <h3>Purchase History</h3>
          <Accordion defaultActiveKey="0">
            {carts?.map((cart, index) => (
              <Accordion.Item eventKey={index.toString()} key={index}>
                <Accordion.Header>
                  <div className="d-flex justify-content-between w-100">
                    <span>{cart.date}</span>
                    <span>Total: {cart.total}</span>
                  </div>
                </Accordion.Header>
                <Accordion.Body>
                  <Table striped bordered hover>
                    <thead>
                      <tr>
                        <th>Image</th>
                        <th>Name</th>
                        <th>Author</th>
                        <th>Price</th>
                        <th>Borrow Days</th>
                      </tr>
                    </thead>
                    <tbody>
                      {cart.items?.map((item, itemIndex) => (
                        <tr 
                          key={itemIndex} 
                          onClick={() => navigate(`/Review/${item.name}`)} // Step 3: Add onClick handler
                          style={{ cursor: 'pointer' }} // Add pointer cursor
                        >
                          <td>
                            <img 
                              src={item.image} 
                              alt={item.name} 
                              style={{ width: '50px', height: 'auto' }}
                            />
                          </td>
                          <td>{item.name}</td>
                          <td>{item.author}</td>
                          <td>
                            ${item.price} {/* Simplified price display */}
                          </td>
                          <td>
                            {item.isborrowed === 'Not Borrowed' 
                              ? <span className="text-muted">{item.borrowDays}</span>
                              : `${item.borrowDays} days`
                            }
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </Accordion.Body>
              </Accordion.Item>
            ))}
          </Accordion>
        </div>
      </div>
    </div>
  );
};

export default History;