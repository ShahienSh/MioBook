import React, { useEffect, useState } from 'react';
import { Accordion, Table, Spinner } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import auth from '../utils/auth';

const History = () => {
  const [carts, setCarts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchPurchaseHistory = async () => {
      try {
        setLoading(true);
        const response = await auth.api.get('/purchase');
        const data = response.data;
        
        if (data.success === "true" && data.data && data.data.purchaseHistory) {
          const transformed = data.data.purchaseHistory.map(purchase => ({
            date: new Date(purchase.timestamp).toLocaleString(),
            total: `$${purchase.total}`,
            items: purchase.items.map((item, index) => {
              // Get borrow information from show_cart if available
              const showCartItem = purchase.show_cart?.[index];
              const isBorrowed = showCartItem?.isBorrowed || false;
              
              return {
                id: item.id,
                image: item.imageCover || 'https://via.placeholder.com/50x75.png?text=No+Image',
                name: item.title,
                author: item.author.name,
                price: showCartItem?.finalPrice || item.price,
                borrowDays: isBorrowed ? showCartItem?.borrowDays || 'N/A' : 'Not Borrowed',
                isBorrowed: isBorrowed
              };
            })
          }));
          setCarts(transformed);
        } else if (data.success === "false" && data.message === "No purchase history found!(empty)") {
          // This is not an error, just no history yet
          setCarts([]);
        } else {
          console.error('Invalid data structure:', data);
          setError('Could not retrieve purchase history data');
        }
      } catch (err) {
        console.error('Error fetching history:', err);
        setError('Failed to load purchase history. Please try again later.');
      } finally {
        setLoading(false);
      }
    };
    
    fetchPurchaseHistory();
  }, []);
  

  if (loading) {
    return <div className="text-center my-5"><Spinner animation="border" /></div>;
  }

  if (error) {
    return <div className="alert alert-danger m-5">{error}</div>;
  }

  return (
    <div className="cart-checkout-page">
      <div className="container my-5">
        <div className="history-section">
          <h3>Purchase History</h3>
          {carts.length === 0 ? (
            <div className="alert alert-info">No purchase history found.</div>
          ) : (
            <Accordion defaultActiveKey="0">
              {carts.map((cart, index) => (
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
                          <th>Status</th>
                          <th>Borrow Days</th>
                        </tr>
                      </thead>
                      <tbody>
                        {cart.items.map((item, itemIndex) => (
                          <tr 
                            key={itemIndex} 
                            onClick={() => navigate(`/Review/${item.name}`)} 
                            style={{ cursor: 'pointer' }}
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
                            <td>${Number(item.price).toFixed(2)}</td>
                            <td>
                              {item.isBorrowed ? (
                                <span className="badge bg-warning">Borrowed</span>
                              ) : (
                                <span className="badge bg-success">Purchased</span>
                              )}
                            </td>
                            <td>
                              {item.isBorrowed ? item.borrowDays : "-"}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </Table>
                  </Accordion.Body>
                </Accordion.Item>
              ))}
            </Accordion>
          )}
        </div>
      </div>
    </div>
  );
};

export default History;